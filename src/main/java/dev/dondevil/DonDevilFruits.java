package dev.dondevil;
import com.mojang.brigadier.arguments.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.dondevil.core.*;
import java.util.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class DonDevilFruits implements ModInitializer {
    public static final String ID = "dondevilfruits";
    public static Identifier id(String path) { return Identifier.fromNamespaceAndPath(ID, path); }

    static final Codec<PlayerData> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.STRING.fieldOf("fruit").forGetter(PlayerData::fruit),
        Codec.INT.fieldOf("energy").forGetter(PlayerData::energy),
        Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("mastery").forGetter(PlayerData::masteryXp),
        Codec.unboundedMap(Codec.STRING, Codec.LONG).fieldOf("cooldowns").forGetter(PlayerData::cooldownUntil)
    ).apply(i, PlayerData::new));

    public static final AttachmentType<PlayerData> DATA = AttachmentRegistry.create(id("player"), b -> b
        .persistent(CODEC).copyOnDeath()
        .syncWith(ByteBufCodecs.fromCodecWithRegistries(CODEC), AttachmentSyncPredicate.targetOnly()));

    /** The client sends only the slot; the server decides everything else. */
    public record UseAbility(int slot) implements CustomPacketPayload {
        public static final Type<UseAbility> TYPE = new Type<>(id("use_ability"));
        public static final StreamCodec<RegistryFriendlyByteBuf, UseAbility> STREAM =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, UseAbility::slot, UseAbility::new);
        @Override public Type<UseAbility> type() { return TYPE; }
    }

    public static PlayerData data(Player p) { return p.getAttachedOrElse(DATA, PlayerData.EMPTY); }

    static class FruitItem extends Item {
        private final String fruit;
        private final Map<UUID, Long> pending = new HashMap<>();
        FruitItem(String fruit, Properties props) { super(props); this.fruit = fruit; }
        @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (!(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
            var d = data(p);
            long now = level.getGameTime();
            if (d.fruit().equals(fruit)) return InteractionResult.FAIL;
            Long asked = pending.get(p.getUUID());
            if (!d.fruit().isEmpty() && (asked == null || now - asked > 100 || now < asked)) {
                pending.put(p.getUUID(), now);
                p.displayClientMessage(Component.translatable("msg.dondevilfruits.confirm"), false);
                return InteractionResult.SUCCESS;
            }
            pending.remove(p.getUUID());
            p.setAttached(DATA, d.withFruit(fruit));
            p.getItemInHand(hand).consume(1, p);
            p.displayClientMessage(Component.translatable("msg.dondevilfruits.eaten",
                Component.translatable("item.dondevilfruits." + fruit)), false);
            return InteractionResult.SUCCESS;
        }
    }

    @Override public void onInitialize() {
        for (var f : Fruits.ALL) {
            var key = ResourceKey.create(Registries.ITEM, id(f.id()));
            Registry.register(BuiltInRegistries.ITEM, key, new FruitItem(f.id(), new Item.Properties().setId(key).stacksTo(1)));
        }
        PayloadTypeRegistry.playC2S().register(UseAbility.TYPE, UseAbility.STREAM);
        ServerPlayNetworking.registerGlobalReceiver(UseAbility.TYPE, (payload, context) -> {
            var p = context.player();
            if (!p.isAlive() || p.isSpectator()) return;
            var d = data(p);
            long now = p.level().getGameTime();
            var spec = Skills.get(d.fruit(), payload.slot());
            var result = d.check(payload.slot(), spec.map(Skills.Spec::cost).orElse(0), now);
            if (result == PlayerData.Result.OK && spec.isPresent()) {
                // Save the cost first: kills during the cast add XP to the same data.
                p.setAttached(DATA, d.spend(payload.slot(), spec.get().cost(), now + spec.get().cooldownTicks()));
                Abilities.cast(p, d.fruit(), payload.slot());
                return;
            }
            p.displayClientMessage(Component.translatable("msg.dondevilfruits.result." + result.name().toLowerCase(Locale.ROOT)), true);
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> Abilities.tick());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> Abilities.clear());
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 20 != 0) return;
            for (var p : server.getPlayerList().getPlayers()) {
                var d = data(p);
                Abilities.passive(p, d.fruit());
                // Flame passive
                if (d.fruit().equals("flame")) p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false));
                if (d.energy() < PlayerData.MAX_ENERGY) p.setAttached(DATA, d.withEnergy(d.energy() + 2));
            }
        });
        // Mastery XP only from hostile mobs killed by a skill.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            var p = Abilities.casting;
            if (p != null && entity instanceof Enemy && source.getEntity() == p)
                p.setAttached(DATA, data(p).gainXp(20));
        });
        // Spike passive: reflect part of melee damage.
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
            if (entity instanceof ServerPlayer p && data(p).fruit().equals("spike") && !source.is(DamageTypes.THORNS)
                    && source.getDirectEntity() instanceof LivingEntity attacker && attacker != p)
                attacker.hurtServer(p.level(), p.level().damageSources().thorns(p), taken * 0.2f);
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> dispatcher.register(
            Commands.literal("devilfruit").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("mastery").then(Commands.argument("level", IntegerArgumentType.integer(1, 600)).executes(c -> {
                    var p = c.getSource().getPlayerOrException();
                    p.setAttached(DATA, data(p).withMastery(IntegerArgumentType.getInteger(c, "level")));
                    return 1;
                })))
                .then(Commands.literal("energy").executes(c -> {
                    var p = c.getSource().getPlayerOrException();
                    p.setAttached(DATA, data(p).withEnergy(PlayerData.MAX_ENERGY));
                    return 1;
                }))
                .then(Commands.literal("reset").executes(c -> {
                    c.getSource().getPlayerOrException().setAttached(DATA, PlayerData.EMPTY);
                    return 1;
                }))));
    }
}

package dev.dondevil;
import dev.dondevil.core.Kits;
import dev.dondevil.core.Looks;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.core.particles.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.*;

/** Server-side skills. No blocks are changed. Vanilla particles are temporary. */
final class Abilities {
    static ServerPlayer casting;

    static void cast(ServerPlayer p, String fruit, int slot) {
        casting = p;
        try {
            var level = p.level();
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1f, fruit.equals("flame") ? 1f : 1.6f);
            signature(p, level, Looks.ALL.get(fruit), slot);
            if (fruit.equals("flame")) flame(p, level, slot);
            else if (fruit.equals("spike")) spike(p, level, slot);
            else move(p, level, Kits.ALL.get(fruit), slot);
        } finally { casting = null; }
    }

    private record Task(ServerPlayer owner, ServerLevel level, String fruit, long at, Runnable run) {}
    private static final List<Task> TASKS = new ArrayList<>();

    private static void later(ServerPlayer p, ServerLevel level, int delay, Runnable run) {
        TASKS.add(new Task(p, level, DonDevilFruits.data(p).fruit(), level.getGameTime() + delay, run));
    }

    /** Runs delayed hits. A task is dropped if its owner died, left, changed dimension or fruit. */
    static void tick() {
        var due = new ArrayList<Task>();
        TASKS.removeIf(t -> {
            if (t.owner.isRemoved() || !t.owner.isAlive() || t.owner.level() != t.level
                    || !DonDevilFruits.data(t.owner).fruit().equals(t.fruit)) return true;
            if (t.level.getGameTime() < t.at) return false;
            due.add(t);
            return true;
        });
        for (var t : due) {
            casting = t.owner;
            try { t.run.run(); } finally { casting = null; }
        }
    }

    static void clear() { TASKS.clear(); }

    /** Animated coloured effect around the caster: 7 patterns x arm count, larger for stronger slots. */
    private static void signature(ServerPlayer p, ServerLevel level, Looks.Look look, int slot) {
        var main = new DustParticleOptions(look.color(), 1.4f);
        var accent = new DustParticleOptions(look.accent(), 1.0f);
        var origin = p.position();
        double size = 1.2 + slot * 0.35;
        // Layer 2: rotating double magic circle with a star, then a closing flash.
        for (int frame = 0; frame < 5; frame++) {
            int n = frame;
            later(p, level, frame * 3, () -> {
                double turn = n * 0.25, radius = size + 0.8;
                for (int i = 0; i < 40; i++) {
                    double angle = Math.PI * 2 * i / 40 + turn;
                    burst(level, main, polar(origin, angle, radius, 0.1), 1, 0);
                    burst(level, accent, polar(origin, -angle, radius * 0.7, 0.1), 1, 0);
                }
                int points = 3 + look.pattern();
                for (int i = 0; i < points; i++) {
                    var from = polar(origin, Math.PI * 2 * i / points - turn, radius * 0.7, 0.12);
                    var to = polar(origin, Math.PI * 2 * (i + 2) / points - turn, radius * 0.7, 0.12);
                    for (int k = 0; k <= 8; k++) burst(level, accent, from.lerp(to, k / 8.0), 1, 0);
                }
            });
        }
        later(p, level, 16, () -> {
            burst(level, main, origin.add(0, 1, 0), 30 + slot * 20, size * 0.6);
            burst(level, ParticleTypes.END_ROD, origin.add(0, 1, 0), 6 + slot * 4, size * 0.4);
            level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 0.6f + look.pattern() * 0.15f);
        });
        for (int step = 0; step < 8; step++) {
            int s = step;
            later(p, level, step * 2, () -> {
                double f = (s + 1) / 8.0;
                for (int arm = 0; arm < look.arms(); arm++) {
                    double a = Math.PI * 2 * arm / look.arms();
                    var at = switch (look.pattern()) {
                        case 0 -> polar(origin, a + f * 5, size, f * 2.5);          // rising helix
                        case 1 -> polar(origin, a + f, size * f * 2, 0.15);         // expanding star
                        case 2 -> polar(origin, a, size * Math.sin(f * Math.PI), 1 - Math.cos(f * Math.PI)); // sphere
                        case 3 -> polar(origin, a - f * 6, size * (1.2 - f), 0.2 + f); // closing vortex
                        case 4 -> polar(origin, a, size, 3 - f * 3);                // falling pillars
                        case 5 -> polar(origin, a + f * 2, size * f, Math.sin(f * Math.PI) * 2.5); // fountain
                        default -> polar(origin, a + (s % 2) * 0.5, size * (0.5 + s % 3 * 0.4), f * 2); // zigzag
                    };
                    burst(level, main, at, 4, 0.08);
                    burst(level, accent, at.add(0, 0.25, 0), 1, 0.05);
                }
            });
        }
    }

    private static Vec3 polar(Vec3 c, double angle, double radius, double height) {
        return c.add(Math.cos(angle) * radius, height, Math.sin(angle) * radius);
    }

    private static ParticleOptions particle(String name) {
        return (SimpleParticleType) BuiltInRegistries.PARTICLE_TYPE.getValue(Identifier.withDefaultNamespace(name.toLowerCase(Locale.ROOT)));
    }

    private static Holder<MobEffect> buff(String name) {
        return switch (name) {
            case "resist" -> MobEffects.RESISTANCE;
            case "speed" -> MobEffects.SPEED;
            case "strength" -> MobEffects.STRENGTH;
            case "jump" -> MobEffects.JUMP_BOOST;
            case "regen" -> MobEffects.REGENERATION;
            case "fireres" -> MobEffects.FIRE_RESISTANCE;
            case "slowfall" -> MobEffects.SLOW_FALLING;
            case "invis" -> MobEffects.INVISIBILITY;
            default -> throw new IllegalArgumentException(name);
        };
    }

    static void passive(ServerPlayer p, String fruit) {
        var kit = Kits.ALL.get(fruit);
        if (kit != null) p.addEffect(new MobEffectInstance(buff(kit.passive()), 60, 0, true, false));
    }

    private static void status(LivingEntity t, Holder<MobEffect> effect, int ticks, int amplifier) {
        t.addEffect(new MobEffectInstance(effect, ticks, amplifier));
    }

    private static Consumer<LivingEntity> hit(String effect, Vec3 from) {
        return t -> {
            switch (effect) {
                case "fire" -> t.igniteForSeconds(4);
                case "slow" -> status(t, MobEffects.SLOWNESS, 80, 2);
                case "stun" -> { status(t, MobEffects.SLOWNESS, 30, 6); status(t, MobEffects.WEAKNESS, 30, 2); }
                case "freeze" -> { t.setTicksFrozen(200); status(t, MobEffects.SLOWNESS, 60, 3); }
                case "poison" -> status(t, MobEffects.POISON, 100, 1);
                case "wither" -> status(t, MobEffects.WITHER, 80, 0);
                case "weak" -> status(t, MobEffects.WEAKNESS, 100, 1);
                case "blind" -> status(t, MobEffects.DARKNESS, 60, 0);
                case "glow" -> status(t, MobEffects.GLOWING, 120, 0);
                case "levit" -> status(t, MobEffects.LEVITATION, 30, 2);
                case "launch" -> dash(t, new Vec3(0, 0.9, 0));
                case "knock" -> dash(t, t.position().subtract(from).multiply(1, 0, 1).normalize().scale(1.2).add(0, 0.35, 0));
                case "pull" -> dash(t, from.subtract(t.position()).normalize().scale(0.8));
                default -> {}
            }
        };
    }

    private static List<LivingEntity> near(ServerPlayer p, ServerLevel level, Vec3 c, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(radius), t -> valid(p, t))
            .stream().sorted(Comparator.comparingDouble(t -> t.distanceToSqr(c))).limit(16).toList();
    }

    private static void move(ServerPlayer p, ServerLevel level, Kits.Kit kit, int slot) {
        var m = kit.moves().get(slot);
        var fx = particle(kit.particle());
        var look = p.getLookAngle();
        var here = p.position();
        var aim = p.pick(32, 1f, false).getLocation();
        double r = m.range();
        float dmg = m.damage();
        switch (m.shape()) {
            case 'B' -> { var end = line(p, level, fx, r); area(p, level, end, 1.5, dmg, hit(m.effect(), here)); }
            case 'C' -> cone(p, level, fx, r, dmg, hit(m.effect(), here));
            case 'N' -> { ring(level, fx, here, r); area(p, level, here, r, dmg, hit(m.effect(), here)); }
            case 'A' -> {
                var at = p.pick(r, 1f, false).getLocation();
                burst(level, fx, at.add(0, 1, 0), 60, 1.5);
                area(p, level, at, 3.5, dmg, hit(m.effect(), at));
            }
            // Z stays where aimed, S follows the caster. Range is the radius, 5 pulses.
            case 'Z', 'S' -> {
                for (int i = 0; i < 5; i++) later(p, level, i * 20, () -> {
                    var c = m.shape() == 'S' ? p.position() : aim;
                    ring(level, fx, c, r);
                    area(p, level, c, r, dmg, hit(m.effect(), c));
                });
            }
            // Delayed strike with a warning ring so it can be dodged.
            case 'M' -> {
                var at = p.pick(r, 1f, false).getLocation();
                ring(level, fx, at, 5);
                later(p, level, 25, () -> {
                    for (int y = 0; y < 12; y++) burst(level, fx, at.add(0, y, 0), 10, 0.7);
                    burst(level, ParticleTypes.EXPLOSION_EMITTER, at, 1, 0);
                    area(p, level, at, 5, dmg, hit(m.effect(), at));
                });
            }
            // Homing volley on the 5 nearest visible targets.
            case 'V' -> near(p, level, here, r).stream().filter(p::hasLineOfSight).limit(5).forEach(t -> {
                burst(level, fx, t.getBoundingBox().getCenter(), 20, 0.3);
                if (t.hurtServer(level, level.damageSources().indirectMagic(p, p), dmg)) hit(m.effect(), here).accept(t);
            });
            // Chain: jumps between up to 5 targets.
            case 'K' -> {
                var from = aim;
                var left = new ArrayList<>(near(p, level, aim, r));
                for (int i = 0; i < 5 && !left.isEmpty(); i++) {
                    var c = from;
                    var t = left.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(c))).get();
                    left.remove(t);
                    burst(level, fx, t.getBoundingBox().getCenter(), 20, 0.3);
                    if (t.hurtServer(level, level.damageSources().indirectMagic(p, p), dmg)) hit(m.effect(), c).accept(t);
                    from = t.position();
                }
            }
            case 'D' -> {
                dash(p, look.scale(r).add(0, 0.25, 0));
                burst(level, fx, here, 40, 0.5);
                area(p, level, here.add(look.scale(2.5)), 2.5, dmg, hit(m.effect(), here));
            }
            case 'L' -> {
                if (dmg > 0) area(p, level, here, 3.5, dmg, hit(m.effect(), here));
                dash(p, look.multiply(1, 0, 1).normalize().scale(r * 0.6).add(0, r, 0));
                status(p, MobEffects.SLOW_FALLING, 80, 0);
            }
            case 'F' -> { dash(p, look.scale(r).add(0, 0.4, 0)); status(p, MobEffects.SLOW_FALLING, 120, 0); burst(level, fx, here, 40, 0.5); }
            case 'P' -> {
                // Grapple toward a block in sight, or yank nearby targets when damage-free magnet/dark use it on X.
                if (slot == 4) {
                    var spot = p.pick(r, 1f, false);
                    if (spot.getType() != HitResult.Type.MISS) dash(p, spot.getLocation().subtract(here).normalize().scale(2).add(0, 0.4, 0));
                } else {
                    burst(level, fx, aim, 40, 1);
                    near(p, level, aim, 8).forEach(hit("pull", aim));
                }
            }
            case 'T' -> {
                // Walk back from the aim point until the player fits in a loaded chunk.
                var hitPos = p.pick(r, 1f, false).getLocation();
                for (double d = hitPos.distanceTo(p.getEyePosition()) - 0.5; d > 1; d -= 0.5) {
                    var to = here.add(look.scale(d));
                    var box = p.getBoundingBox().move(to.subtract(here));
                    if (level.hasChunkAt(BlockPos.containing(to)) && level.getWorldBorder().isWithinBounds(box) && level.noCollision(p, box)) {
                        burst(level, fx, here, 30, 0.5);
                        p.teleportTo(to.x, to.y, to.z);
                        p.resetFallDistance();
                        burst(level, fx, to, 30, 0.5);
                        break;
                    }
                }
            }
            case 'U' -> { status(p, buff(m.effect()), (int) r * 20, 1); ring(level, fx, here.add(0, 1, 0), 1.2); }
            case 'H' -> {
                ring(level, fx, here, r);
                level.getEntitiesOfClass(ServerPlayer.class, p.getBoundingBox().inflate(r), a -> a.isAlive() && (a == p || a.isAlliedTo(p)))
                    .forEach(a -> a.heal(dmg));
            }
            default -> throw new IllegalStateException("shape " + m.shape());
        }
    }

    private static void flame(ServerPlayer p, ServerLevel level, int slot) {
        var fire = ParticleTypes.FLAME;
        Consumer<LivingEntity> burn = t -> t.igniteForSeconds(4);
        switch (slot) {
            case 0 -> { var end = line(p, level, fire, 16); area(p, level, end, 2.5, 6, burn); }
            case 1 -> { ring(level, fire, p.position(), 4); area(p, level, p.position(), 4.5, 7, burn); }
            case 2 -> cone(p, level, fire, 9, 8, burn);
            case 3 -> {
                var at = p.pick(32, 1f, false).getLocation();
                for (int y = 0; y < 14; y++) burst(level, ParticleTypes.LAVA, at.add(0, y, 0), 8, 0.6);
                burst(level, ParticleTypes.EXPLOSION_EMITTER, at, 1, 0);
                area(p, level, at, 6, 18, burn);
            }
            default -> { dash(p, p.getLookAngle().scale(1.6).add(0, 0.3, 0)); burst(level, fire, p.position(), 40, 0.5); }
        }
    }

    private static void spike(ServerPlayer p, ServerLevel level, int slot) {
        var thorn = ParticleTypes.CRIT;
        Consumer<LivingEntity> none = t -> {};
        switch (slot) {
            case 0 -> { var end = line(p, level, thorn, 20); area(p, level, end, 1.5, 7, none); }
            case 1 -> {
                var dir = p.getLookAngle().multiply(1, 0, 1).normalize();
                for (int i = 2; i <= 10; i += 2) {
                    var at = p.position().add(dir.scale(i));
                    for (int y = 0; y < 4; y++) burst(level, thorn, at.add(0, y * 0.5, 0), 6, 0.2);
                    area(p, level, at, 1.5, 6, t -> dash(t, new Vec3(0, 0.6, 0)));
                }
            }
            case 2 -> {
                p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160, 1));
                ring(level, thorn, p.position().add(0, 1, 0), 1.2);
            }
            case 3 -> {
                for (int r = 2; r <= 8; r += 2) ring(level, thorn, p.position().add(0, 0.5, 0), r);
                area(p, level, p.position(), 8, 14, t -> t.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 2)));
            }
            default -> {
                dash(p, p.getLookAngle().multiply(1, 0, 1).normalize().scale(1.8).add(0, 0.2, 0));
                area(p, level, p.position().add(p.getLookAngle().scale(2)), 2.5, 5, none);
            }
        }
    }

    private static void area(ServerPlayer p, ServerLevel level, Vec3 c, double radius, float damage, Consumer<LivingEntity> onHit) {
        var box = new AABB(c, c).inflate(radius);
        level.getEntitiesOfClass(LivingEntity.class, box, t -> valid(p, t)).stream().limit(16).forEach(t -> {
            if (t.hurtServer(level, level.damageSources().indirectMagic(p, p), damage)) onHit.accept(t);
        });
    }

    private static boolean valid(ServerPlayer p, LivingEntity t) {
        if (t == p || !t.isAlive() || t instanceof ArmorStand) return false;
        return !(t instanceof OwnableEntity o && o.getOwner() == p);
    }

    /** Beam that stops at the first block or living target. */
    private static Vec3 line(ServerPlayer p, ServerLevel level, ParticleOptions particle, double range) {
        var start = p.getEyePosition();
        var dir = p.getLookAngle();
        var max = p.pick(range, 1f, false).getLocation().distanceTo(start);
        var at = start;
        for (double d = 1; d <= max; d += 0.5) {
            at = start.add(dir.scale(d));
            burst(level, particle, at, 2, 0.05);
            if (!level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(0.4), t -> valid(p, t)).isEmpty()) break;
        }
        return at;
    }

    private static void cone(ServerPlayer p, ServerLevel level, ParticleOptions particle, double range, float damage, Consumer<LivingEntity> onHit) {
        var eye = p.getEyePosition();
        var dir = p.getLookAngle();
        for (int i = 1; i <= range; i++) burst(level, particle, eye.add(dir.scale(i)), i * 4, i * 0.15);
        level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range), t -> {
            var to = t.getBoundingBox().getCenter().subtract(eye);
            return valid(p, t) && to.length() <= range && to.normalize().dot(dir) > 0.8 && p.hasLineOfSight(t);
        }).stream().limit(16).forEach(t -> {
            if (t.hurtServer(level, level.damageSources().indirectMagic(p, p), damage)) onHit.accept(t);
        });
    }

    private static void dash(LivingEntity e, Vec3 velocity) {
        e.setDeltaMovement(velocity);
        e.hurtMarked = true;
        e.resetFallDistance();
    }
    private static void burst(ServerLevel level, ParticleOptions particle, Vec3 at, int count, double spread) {
        level.sendParticles(particle, at.x, at.y, at.z, count, spread, spread, spread, 0.01);
    }
    private static void ring(ServerLevel level, ParticleOptions particle, Vec3 c, double r) {
        for (int i = 0; i < 32; i++) {
            double a = Math.PI * 2 * i / 32;
            burst(level, particle, c.add(Math.cos(a) * r, 0.2, Math.sin(a) * r), 2, 0.1);
        }
    }
}

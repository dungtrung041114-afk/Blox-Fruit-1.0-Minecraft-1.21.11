package dev.dondevil.client;
import com.mojang.blaze3d.platform.InputConstants;
import dev.dondevil.DonDevilFruits;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class DonDevilClient implements ClientModInitializer {
    private boolean combat;
    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(DonDevilFruits.id("main"));

    private static KeyMapping key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.dondevilfruits." + name, InputConstants.Type.KEYSYM, code, CATEGORY));
    }

    @Override public void onInitializeClient() {
        var toggle = key("combat", GLFW.GLFW_KEY_R);
        KeyMapping[] skills = { key("skill1", GLFW.GLFW_KEY_Z), key("skill2", GLFW.GLFW_KEY_X), key("skill3", GLFW.GLFW_KEY_C),
            key("skill4", GLFW.GLFW_KEY_V), key("move", GLFW.GLFW_KEY_F) };
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) combat = !combat;
            for (int i = 0; i < skills.length; i++) {
                while (skills[i].consumeClick()) {
                    if (combat && client.player != null) ClientPlayNetworking.send(new DonDevilFruits.UseAbility(i));
                }
            }
        });
        HudElementRegistry.addLast(DonDevilFruits.id("status"), (graphics, delta) -> {
            var mc = Minecraft.getInstance();
            if (mc.player == null) return;
            var d = DonDevilFruits.data(mc.player);
            if (d.fruit().isEmpty()) return;
            var name = Component.translatable("item.dondevilfruits." + d.fruit());
            graphics.drawString(mc.font, name, 8, 8, combat ? 0xFFFF5555 : 0xFFFFFFFF, true);
            graphics.drawString(mc.font, "Mastery " + d.mastery(), 8, 20, 0xFFFFD700, true);
            graphics.fill(8, 32, 108, 37, 0x80000000);
            graphics.fill(8, 32, 8 + d.energy(), 37, 0xFF33CCFF);
        });
    }
}

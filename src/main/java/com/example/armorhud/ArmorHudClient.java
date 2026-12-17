package com.example.armorhud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ArmorHudClient implements ClientModInitializer {
    private static boolean hudEnabled = true;
    private static KeyBinding toggleKey;
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.armorhud.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, "category.armorhud"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                hudEnabled = !hudEnabled;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("Armor HUD: " + (hudEnabled ? "§aВКЛ" : "§cВЫКЛ")), true);
                }
            }
        });
        HudRenderCallback.EVENT.register(this::renderArmorHud);
    }

    private void renderArmorHud(DrawContext context, RenderTickCounter tickCounter) {
        if (!hudEnabled) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        int x = 8, y = 8;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (stack.isEmpty() || !stack.isDamageable()) continue;
            int maxDamage = stack.getMaxDamage();
            int remaining = maxDamage - stack.getDamage();
            float ratio = (float) remaining / maxDamage;
            int color = ratio > 0.6f ? 0xFF55FF55 : (ratio > 0.25f ? 0xFFFFFF55 : 0xFFFF5555);
            context.drawItem(stack, x, y);
            context.drawTextWithShadow(client.textRenderer, remaining + " / " + maxDamage, x + 20, y + 4, color);
            y += 18;
        }
    }
}

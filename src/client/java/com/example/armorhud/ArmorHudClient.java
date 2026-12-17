package com.example.armorhud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class ArmorHudClient implements ClientModInitializer {
    private static boolean hudEnabled = true;
    private static KeyMapping toggleKey;
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.armorhud.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.armorhud"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                hudEnabled = !hudEnabled;
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.literal("Armor HUD: " + (hudEnabled ? "§aВКЛ" : "§cВЫКЛ")),
                            true
                    );
                }
            }
        });

        HudRenderCallback.EVENT.register(this::renderArmorHud);
    }

    private void renderArmorHud(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!hudEnabled) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;

        int x = 8;
        int y = 8;

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = client.player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;

            int maxDamage = stack.getMaxDamage();
            int remaining = maxDamage - stack.getDamageValue();
            float ratio = (float) remaining / maxDamage;
            int color = ratio > 0.6f ? 0xFF55FF55 : (ratio > 0.25f ? 0xFFFFFF55 : 0xFFFF5555);

            graphics.renderItem(stack, x, y);
            graphics.drawString(client.font, remaining + " / " + maxDamage, x + 20, y + 4, color, true);
            y += 18;
        }
    }
}

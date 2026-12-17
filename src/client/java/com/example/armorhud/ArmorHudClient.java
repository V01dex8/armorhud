package com.example.armorhud;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorHudClient implements ClientModInitializer {
    private static boolean hudEnabled = true;
    private static KeyMapping toggleKey;
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    @Override
    public void onInitializeClient() {
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.armorhud.toggle",
                InputConstants.KEY_H,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                hudEnabled = !hudEnabled;
                if (client.player != null) {
                    client.player.sendOverlayMessage(
                            Component.literal("Armor HUD: " + (hudEnabled ? "§aВКЛ" : "§cВЫКЛ"))
                    );
                }
            }
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("armorhud", "durability"),
                this::renderArmorHud
        );
    }

    private void renderArmorHud(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!hudEnabled) return;
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        int x = 8;
        int y = 8;

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = client.player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;

            int maxDamage = stack.getMaxDamage();
            int remaining = maxDamage - stack.getDamageValue();
            float ratio = (float) remaining / maxDamage;
            int color = ratio > 0.6f ? 0xFF55FF55 : (ratio > 0.25f ? 0xFFFFFF55 : 0xFFFF5555);

            graphics.item(stack, x, y);
            graphics.text(client.font, remaining + " / " + maxDamage, x + 20, y + 4, color, true);
            y += 18;
        }
    }
}

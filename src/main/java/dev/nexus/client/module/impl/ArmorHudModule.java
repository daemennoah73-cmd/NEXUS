package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ArmorHudModule extends Module {
    private static ArmorHudModule instance;

    public ArmorHudModule() {
        super("Armor HUD", "Displays equipped armor and remaining durability.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "armor_hud"),
                ArmorHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || !HudModule.isMasterEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        int y = 88;
        graphics.text(client.font, "Armor: " + client.player.getArmorValue(), 8, y, 0xFFE0C8FF, true);
        y += 12;

        String[] slots = {"Helmet", "Chest", "Leggings", "Boots"};
        EquipmentSlot[] equipmentSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int index = 0; index < equipmentSlots.length; index++) {
            ItemStack stack = client.player.getItemBySlot(equipmentSlots[index]);
            String line;
            if (stack.isEmpty()) {
                line = slots[index] + ": --";
            } else if (stack.getMaxDamage() > 0) {
                int remaining = stack.getMaxDamage() - stack.getDamageValue();
                int percent = Math.round(remaining * 100.0f / stack.getMaxDamage());
                line = slots[index] + ": " + percent + "%";
            } else {
                line = slots[index] + ": Ready";
            }
            graphics.text(client.font, line, 8, y, 0xFFD8D8D8, true);
            y += 12;
        }
    }
}

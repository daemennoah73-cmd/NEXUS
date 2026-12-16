package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ArmorHudModule extends Module {
    private static ArmorHudModule instance;
    private final BooleanSetting showTotal = addBooleanSetting("Show armor total", "Display the combined armor value.", true);
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 300, 4);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 88, 0, 220, 4);
    private final BooleanSetting hideEmpty = addBooleanSetting("Hide empty slots", "Only show armor pieces that are equipped.", false);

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
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        int y = (int) instance.yOffset.value();
        if (instance.showTotal.value()) {
            graphics.text(client.font, "Armor: " + client.player.getArmorValue(), (int) instance.xOffset.value(), y, 0xFFE0B5FF, true);
            y += 12;
        }

        String[] slots = {"Helmet", "Chest", "Leggings", "Boots"};
        EquipmentSlot[] equipmentSlots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int index = 0; index < equipmentSlots.length; index++) {
            ItemStack stack = client.player.getItemBySlot(equipmentSlots[index]);
            String line;
            if (stack.isEmpty()) {
                if (instance.hideEmpty.value()) continue;
                line = slots[index] + ": --";
            } else if (stack.getMaxDamage() > 0) {
                int remaining = stack.getMaxDamage() - stack.getDamageValue();
                int percent = Math.round(remaining * 100.0f / stack.getMaxDamage());
                line = slots[index] + ": " + percent + "%";
            } else {
                line = slots[index] + ": Ready";
            }
            graphics.text(client.font, line, (int) instance.xOffset.value(), y, 0xFFD8D8D8, true);
            y += 12;
        }
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ArmorWarningHudModule extends Module {
    private static ArmorWarningHudModule instance;
    private final NumberSetting warningPercent = addNumberSetting("Warning threshold", "Warn when equipped armor reaches this durability percentage.", 20, 5, 60, 5);

    public ArmorWarningHudModule() {
        super("Armor Warning", "Warns when an equipped armor piece is close to breaking.", ModuleCategory.PLAYER);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "armor_warning_hud"), ArmorWarningHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        String[] names = {"HELM", "CHEST", "LEGS", "BOOTS"};
        int y = client.getWindow().getGuiScaledHeight() - 70;
        int line = 0;
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = client.player.getItemBySlot(slots[i]);
            if (stack.isEmpty() || stack.getMaxDamage() <= 0) continue;
            int remaining = stack.getMaxDamage() - stack.getDamageValue();
            int percent = Math.round(remaining * 100.0F / stack.getMaxDamage());
            if (percent > instance.warningPercent.value()) continue;
            String text = names[i] + " DURABILITY  " + percent + "%";
            graphics.fill(6, y + line * 13 - 2, 12 + client.font.width(text), y + line * 13 + 11, 0xD92A1018);
            graphics.text(client.font, text, 10, y + line * 13, 0xFFFF6B78, true);
            line++;
        }
    }
}

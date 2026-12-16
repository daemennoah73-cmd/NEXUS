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
import java.util.ArrayList;
import java.util.List;

public final class LowDurabilityHudModule extends Module {
    private static LowDurabilityHudModule instance;
    private final NumberSetting threshold = addNumberSetting("Warning threshold", "Warn when remaining durability is at or below this percentage.", 20, 1, 50, 1);
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 190, 0, 300, 2);
    private final BooleanSetting includeHands = addBooleanSetting("Include held items", "Also checks the main hand and offhand.", true);

    public LowDurabilityHudModule() {
        super("Low Durability Alert", "Lists equipped gear that is close to breaking.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "low_durability_hud"), LowDurabilityHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;

        List<String> warnings = new ArrayList<>();
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (EquipmentSlot slot : slots) addIfLow(client.player.getItemBySlot(slot), slot.getName(), warnings);
        if (instance.includeHands.value()) {
            addIfLow(client.player.getItemBySlot(EquipmentSlot.MAINHAND), "Main hand", warnings);
            addIfLow(client.player.getItemBySlot(EquipmentSlot.OFFHAND), "Offhand", warnings);
        }
        int y = (int) instance.yOffset.value();
        if (warnings.isEmpty()) return;
        graphics.text(client.font, "DURABILITY WARNING", (int) instance.xOffset.value(), y, 0xFFFF6878, true);
        for (String warning : warnings) {
            y += 12;
            graphics.text(client.font, warning, (int) instance.xOffset.value(), y, 0xFFFFA0A8, true);
        }
    }

    private static void addIfLow(ItemStack stack, String label, List<String> warnings) {
        if (stack.isEmpty() || stack.getMaxDamage() <= 0) return;
        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        int percent = Math.round(remaining * 100.0f / stack.getMaxDamage());
        if (percent <= instance.threshold.value()) warnings.add(label + ": " + percent + "%");
    }
}

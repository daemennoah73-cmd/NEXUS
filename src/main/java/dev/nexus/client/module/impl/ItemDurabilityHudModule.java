package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ItemDurabilityHudModule extends Module {
    private static ItemDurabilityHudModule instance;

    public ItemDurabilityHudModule() {
        super("Item Durability", "Displays durability for your main-hand and off-hand items.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "item_durability_hud"),
                ItemDurabilityHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        drawItem(graphics, client, "Main hand", EquipmentSlot.MAINHAND, 148);
        drawItem(graphics, client, "Off hand", EquipmentSlot.OFFHAND, 160);
    }

    private static void drawItem(GuiGraphicsExtractor graphics, Minecraft client, String label,
                                 EquipmentSlot slot, int y) {
        ItemStack stack = client.player.getItemBySlot(slot);
        String line;
        int color = 0xFFD8D8D8;
        if (stack.isEmpty()) {
            line = label + ": --";
        } else if (stack.getMaxDamage() > 0) {
            int remaining = stack.getMaxDamage() - stack.getDamageValue();
            int percent = Math.round(remaining * 100.0f / stack.getMaxDamage());
            color = percent <= 15 ? 0xFFFF626E : percent <= 35 ? 0xFFFFC45B : 0xFF78D9AE;
            line = label + ": " + percent + "% (" + remaining + ")";
        } else {
            line = label + ": " + stack.getHoverName().getString();
        }
        graphics.text(client.font, line, 8, y, color, true);
    }
}

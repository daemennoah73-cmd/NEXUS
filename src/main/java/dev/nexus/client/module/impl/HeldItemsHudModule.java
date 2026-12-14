package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class HeldItemsHudModule extends Module {
    private static HeldItemsHudModule instance;

    public HeldItemsHudModule() {
        super("Held Items HUD", "Displays the names and stack counts of both held items.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "held_items_hud"),
                HeldItemsHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        ItemStack main = client.player.getItemBySlot(EquipmentSlot.MAINHAND);
        ItemStack off = client.player.getItemBySlot(EquipmentSlot.OFFHAND);
        String mainText = "Main: " + describe(main);
        String offText = "Off: " + describe(off);
        int width = client.getWindow().getGuiScaledWidth();
        int y = client.getWindow().getGuiScaledHeight() - 64;
        graphics.text(client.font, mainText, (width - client.font.width(mainText)) / 2, y, 0xFFFFFFFF, true);
        graphics.text(client.font, offText, (width - client.font.width(offText)) / 2, y + 12, 0xFFD8D8D8, true);
    }

    private static String describe(ItemStack stack) {
        if (stack.isEmpty()) {
            return "--";
        }
        String name = stack.getHoverName().getString();
        return stack.getCount() > 1 ? name + " x" + stack.getCount() : name;
    }
}

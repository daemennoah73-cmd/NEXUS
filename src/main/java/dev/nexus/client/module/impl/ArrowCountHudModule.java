package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ArrowCountHudModule extends Module {
    private static ArrowCountHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 336, 0, 380, 2);
    private final BooleanSetting showZero = addBooleanSetting("Show when empty", "Keep the counter visible when no regular arrows are carried.", false);

    public ArrowCountHudModule() {
        super("Arrow Count HUD", "Counts regular arrows in your inventory and hotbar.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "arrow_count_hud"), ArrowCountHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        int count = 0;
        for (ItemStack stack : client.player.getInventory().getNonEquipmentItems()) {
            if (stack.is(Items.ARROW)) count += stack.getCount();
        }
        if (count == 0 && !instance.showZero.value()) return;
        String line = "ARROWS  " + count;
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFE6D9A8, true);
    }
}

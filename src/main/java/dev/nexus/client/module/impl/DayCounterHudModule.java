package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class DayCounterHudModule extends Module {
    private static DayCounterHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 32, 0, 300, 2);
    private final BooleanSetting showTotalTicks = addBooleanSetting("Show total world ticks", "Adds the world's total elapsed tick count.", false);

    public DayCounterHudModule() {
        super("Day Counter HUD", "Displays the current Minecraft world day.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "day_counter_hud"), DayCounterHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.level == null || client.player == null || client.gui.hud.isHidden()) return;

        long ticks = Math.max(0L, client.level.getGameTime());
        long day = ticks / 24000L + 1L;
        String line = "WORLD DAY  " + day;
        if (instance.showTotalTicks.value()) line += "  •  " + ticks + " ticks";
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFFFD28A, true);
    }
}

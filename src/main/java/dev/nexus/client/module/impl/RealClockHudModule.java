package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.ModeSetting;
import dev.nexus.client.module.NumberSetting;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class RealClockHudModule extends Module {
    private static RealClockHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 224, 0, 300, 2);
    private final ModeSetting format = addModeSetting("Time format", "Choose 24-hour or 12-hour time.", List.of("24-hour", "12-hour"), "24-hour");
    private final BooleanSetting showSeconds = addBooleanSetting("Show seconds", "Include seconds in the clock.", true);

    public RealClockHudModule() {
        super("Real Clock HUD", "Displays your computer's local time on the game HUD.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "real_clock_hud"), RealClockHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        String pattern;
        if ("12-hour".equals(instance.format.value())) pattern = instance.showSeconds.value() ? "hh:mm:ss a" : "hh:mm a";
        else pattern = instance.showSeconds.value() ? "HH:mm:ss" : "HH:mm";
        String line = "LOCAL TIME  " + LocalTime.now().format(DateTimeFormatter.ofPattern(pattern, Locale.ROOT));
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFD8C8FF, true);
    }
}

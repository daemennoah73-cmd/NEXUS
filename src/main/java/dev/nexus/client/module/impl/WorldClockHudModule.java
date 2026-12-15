package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class WorldClockHudModule extends Module {
    private static WorldClockHudModule instance;
    private final dev.nexus.client.module.NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 300, 4);
    private final dev.nexus.client.module.NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 20, 0, 220, 4);

    public WorldClockHudModule() {
        super("World Clock HUD", "Displays the current in-game time in a readable clock format.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "world_clock_hud"),
                WorldClockHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.level == null || client.player == null || client.gui.hud.isHidden()) return;

        long ticks = Math.floorMod(client.level.getGameTime(), 24000L);
        int hours = (int) ((ticks / 1000L + 6L) % 24L);
        int minutes = (int) ((ticks % 1000L) * 60L / 1000L);
        String line = String.format(java.util.Locale.ROOT, "WORLD TIME  %02d:%02d", hours, minutes);
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFD8C8FF, true);
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class WorldInfoHudModule extends Module {
    private static WorldInfoHudModule instance;

    public WorldInfoHudModule() {
        super("World Info HUD", "Shows your current dimension, world day, and in-game time.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "world_info_hud"),
                WorldInfoHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || client.player == null
                || client.level == null || client.gui.hud.isHidden()) {
            return;
        }

        long dayTime = client.level.getLevelData().getDayTime();
        long timeOfDay = Math.floorMod(dayTime, 24000L);
        int hours = (int) ((timeOfDay / 1000L + 6L) % 24L);
        int minutes = (int) (timeOfDay % 1000L * 60L / 1000L);
        long day = Math.floorDiv(dayTime, 24000L) + 1L;

        String dimension = client.level.dimension().toString();
        int width = client.getWindow().getGuiScaledWidth();
        String dimensionLine = "Dimension: " + dimension;
        String dayLine = String.format("Day %d  ·  %02d:%02d", day, hours, minutes);
        graphics.text(client.font, dimensionLine,
                width - client.font.width(dimensionLine) - 8, 8, 0xFFD8C8FF, true);
        graphics.text(client.font, dayLine,
                width - client.font.width(dayLine) - 8, 20, 0xFFE6D9A8, true);
    }
}

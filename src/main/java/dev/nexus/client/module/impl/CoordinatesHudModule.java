package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class CoordinatesHudModule extends Module {
    private static CoordinatesHudModule instance;

    public CoordinatesHudModule() {
        super("Coordinates", "Displays your current XYZ position and facing direction.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "coordinates_hud"),
                CoordinatesHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || !HudModule.isMasterEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        var player = client.player;
        String coords = String.format("XYZ: %.1f / %.1f / %.1f",
                player.getX(), player.getY(), player.getZ());
        String facing = "Facing: " + player.getDirection().getName().toUpperCase();
        graphics.text(client.font, coords, 8, 8, 0xFFFFFFFF, true);
        graphics.text(client.font, facing, 8, 20, 0xFFB8C7FF, true);
    }
}

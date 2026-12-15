package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;

public final class PortalCoordinatesHudModule extends Module {
    private static PortalCoordinatesHudModule instance;

    public PortalCoordinatesHudModule() {
        super("Portal Coordinates", "Converts your position to the matching Nether or Overworld portal coordinates.", ModuleCategory.WORLD);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "portal_coordinates_hud"),
                PortalCoordinatesHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.level == null || client.player == null || client.gui.hud.isHidden()) return;

        double scale = client.level.dimension() == Level.NETHER ? 8.0 : 0.125;
        String destination = client.level.dimension() == Level.NETHER ? "OVERWORLD" : "NETHER";
        int x = (int) Math.floor(client.player.getX() * scale);
        int z = (int) Math.floor(client.player.getZ() * scale);
        String line = destination + " PORTAL  X " + x + "  Z " + z;
        graphics.text(client.font, line, 8, 56, 0xFFFFBFA3, true);
    }
}

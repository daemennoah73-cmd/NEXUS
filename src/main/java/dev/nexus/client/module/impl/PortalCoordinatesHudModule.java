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
    private final dev.nexus.client.module.NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 300, 4);
    private final dev.nexus.client.module.NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 56, 0, 220, 4);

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
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFFFBFA3, true);
    }
}

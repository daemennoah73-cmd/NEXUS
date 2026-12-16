package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class NetherCoordinatesHudModule extends Module {
    private static NetherCoordinatesHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 288, 0, 320, 2);

    public NetherCoordinatesHudModule() {
        super("Nether Coordinates HUD", "Converts your position between the Overworld and Nether coordinate scales.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "nether_coordinates_hud"), NetherCoordinatesHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.level == null || client.gui.hud.isHidden()) return;

        String dimension = client.level.dimension().toString();
        double scale;
        String destination;
        if (dimension.contains("the_nether")) {
            scale = 8.0;
            destination = "OVERWORLD";
        } else if (dimension.contains("overworld")) {
            scale = 0.125;
            destination = "NETHER";
        } else {
            return;
        }

        int x = (int) Math.floor(client.player.getX() * scale);
        int z = (int) Math.floor(client.player.getZ() * scale);
        String line = destination + "  X " + x + "  Z " + z;
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFD8C8FF, true);
    }
}

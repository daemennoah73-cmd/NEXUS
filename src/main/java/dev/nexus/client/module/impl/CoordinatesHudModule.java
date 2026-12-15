package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.ModeSetting;
import dev.nexus.client.module.NumberSetting;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class CoordinatesHudModule extends Module {
    private static CoordinatesHudModule instance;
    private final ModeSetting format = addModeSetting("Coordinate format", "Choose the precision of the XYZ readout.", List.of("Precise", "Rounded", "Block"), "Precise");
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 300, 4);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 8, 0, 220, 4);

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
        String coords = switch (instance.format.value()) {
            case "Rounded" -> String.format("XYZ: %.0f / %.0f / %.0f", player.getX(), player.getY(), player.getZ());
            case "Block" -> "XYZ: " + player.blockPosition().getX() + " / " + player.blockPosition().getY() + " / " + player.blockPosition().getZ();
            default -> String.format("XYZ: %.1f / %.1f / %.1f", player.getX(), player.getY(), player.getZ());
        };
        String facing = "Facing: " + player.getDirection().getName().toUpperCase();
        int x = (int) instance.xOffset.value();
        int y = (int) instance.yOffset.value();
        graphics.text(client.font, coords, x, y, 0xFFFFFFFF, true);
        graphics.text(client.font, facing, x, y + 12, 0xFFE0B5FF, true);
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Direction;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;

public final class DirectionHudModule extends Module {
    private static DirectionHudModule instance;

    public DirectionHudModule() {
        super("Direction HUD", "Shows your facing direction and cardinal heading.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "direction_hud"),
                DirectionHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;

        Direction direction = client.player.getDirection();
        String heading = direction.getName().toUpperCase();
        float yaw = client.player.getYRot();
        String line = heading + "  /  " + Math.round(yaw) + "°";
        graphics.text(client.font, line, 8, 8, 0xFFE0B5FF, true);
    }
}

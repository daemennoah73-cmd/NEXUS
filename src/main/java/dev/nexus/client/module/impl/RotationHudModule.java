package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class RotationHudModule extends Module {
    private static RotationHudModule instance;

    public RotationHudModule() {
        super("Rotation HUD", "Displays your current yaw and pitch angles.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "rotation_hud"),
                RotationHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        String line = String.format("Rotation: Yaw %.1f  Pitch %.1f",
                client.player.getYRot(), client.player.getXRot());
        graphics.text(client.font, line, 8, 108, 0xFFFFD29A, true);
    }
}

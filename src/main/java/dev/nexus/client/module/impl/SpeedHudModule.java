package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class SpeedHudModule extends Module {
    private static SpeedHudModule instance;

    public SpeedHudModule() {
        super("Speed HUD", "Displays your horizontal movement speed.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "speed_hud"), SpeedHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || client.player == null || client.gui.hud.isHidden()) return;
        var velocity = client.player.getDeltaMovement();
        double blocksPerSecond = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z) * 20.0;
        graphics.text(client.font, String.format("Speed: %.2f m/s", blocksPerSecond),
                8, 72, 0xFF80D8FF, true);
    }
}

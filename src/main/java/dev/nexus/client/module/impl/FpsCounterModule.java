package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class FpsCounterModule extends Module {
    private static FpsCounterModule instance;

    public FpsCounterModule() {
        super("FPS Counter", "Displays the current client frame rate.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "fps_counter"),
                FpsCounterModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }
        graphics.text(client.font, "FPS: " + client.getFps(), 8, 34, 0xFF8CFFB0, true);
    }
}

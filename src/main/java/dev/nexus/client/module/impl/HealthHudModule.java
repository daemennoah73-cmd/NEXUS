package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class HealthHudModule extends Module {
    private static HealthHudModule instance;

    public HealthHudModule() {
        super("Health HUD", "Displays your current health and hunger.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "health_hud"), HealthHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || client.player == null || client.gui.hud.isHidden()) return;
        var player = client.player;
        graphics.text(client.font, String.format("Health: %.1f / %.1f", player.getHealth(), player.getMaxHealth()),
                8, 48, 0xFFFF7777, true);
        graphics.text(client.font, "Food: " + player.getFoodData().getFoodLevel() + " / 20",
                8, 60, 0xFFFFCC66, true);
    }
}

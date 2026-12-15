package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class BiomeHudModule extends Module {
    private static BiomeHudModule instance;

    public BiomeHudModule() {
        super("Biome HUD", "Displays the biome you are currently standing in.", ModuleCategory.WORLD);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "biome_hud"),
                BiomeHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.level == null || client.player == null || client.gui.hud.isHidden()) return;

        String biome = client.level.getBiome(client.player.blockPosition()).unwrapKey()
                .map(key -> key.location().getPath().replace('_', ' '))
                .orElse("unknown");
        graphics.text(client.font, "BIOME  " + biome.toUpperCase(java.util.Locale.ROOT),
                8, 32, 0xFFC9E8D0, true);
    }
}

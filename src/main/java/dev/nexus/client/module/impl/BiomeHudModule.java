package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class BiomeHudModule extends Module {
    private static BiomeHudModule instance;
    private final dev.nexus.client.module.NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 300, 4);
    private final dev.nexus.client.module.NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 32, 0, 220, 4);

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

        String biome = client.level.getBiome(client.player.blockPosition()).toString();
        graphics.text(client.font, "BIOME  " + biome.toUpperCase(java.util.Locale.ROOT),
                (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFC9E8D0, true);
    }
}

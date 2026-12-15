package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.LightLayer;

public final class LightLevelHudModule extends Module {
    private static LightLevelHudModule instance;
    private final dev.nexus.client.module.NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 300, 4);
    private final dev.nexus.client.module.NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 44, 0, 220, 4);

    public LightLevelHudModule() {
        super("Light Level HUD", "Shows the block light level at your feet for spawn-proofing builds.", ModuleCategory.WORLD);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "light_level_hud"),
                LightLevelHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.level == null || client.player == null || client.gui.hud.isHidden()) return;

        BlockPos pos = client.player.blockPosition();
        int block = client.level.getBrightness(LightLayer.BLOCK, pos);
        int sky = client.level.getBrightness(LightLayer.SKY, pos);
        graphics.text(client.font, "LIGHT  " + block + "  /  SKY  " + sky,
                (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFE6D9A8, true);
    }
}

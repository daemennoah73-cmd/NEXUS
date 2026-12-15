package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class ExperienceHudModule extends Module {
    private static ExperienceHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 300, 4);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 84, 0, 220, 4);

    public ExperienceHudModule() {
        super("Experience HUD", "Shows your XP level and progress to the next level.", ModuleCategory.PLAYER);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "experience_hud"), ExperienceHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        int level = client.player.experienceLevel;
        int progress = Math.round(client.player.experienceProgress * 100.0F);
        String line = "XP  LEVEL " + level + "   " + progress + "%";
        int x = (int) instance.xOffset.value();
        int y = (int) instance.yOffset.value();
        int width = client.font.width(line);
        graphics.fill(x - 4, y - 3, x + width + 5, y + 13, 0xC9161022);
        graphics.text(client.font, line, x, y, 0xFFE0B5FF, true);
        graphics.fill(x, y + 10, x + width, y + 12, 0xFF382746);
        if (progress > 0) graphics.fill(x, y + 10, x + Math.max(1, width * progress / 100), y + 12, 0xFFB45CFF);
    }
}

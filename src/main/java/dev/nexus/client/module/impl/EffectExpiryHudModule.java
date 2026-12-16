package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;

public final class EffectExpiryHudModule extends Module {
    private static EffectExpiryHudModule instance;
    private final NumberSetting warningSeconds = addNumberSetting("Warning time", "Warn when an effect has this many seconds or less remaining.", 15, 3, 60, 1);
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 304, 0, 360, 2);

    public EffectExpiryHudModule() {
        super("Effect Expiry Alert", "Highlights active potion effects that are about to expire.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "effect_expiry_hud"), EffectExpiryHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        int threshold = (int) instance.warningSeconds.value() * 20;
        int y = (int) instance.yOffset.value();
        for (MobEffectInstance effect : client.player.getActiveEffects()) {
            if (effect.isInfiniteDuration() || effect.getDuration() > threshold) continue;
            String name = Component.translatable(effect.getDescriptionId()).getString();
            int seconds = Math.max(0, effect.getDuration()) / 20;
            String line = "EXPIRING  " + name + "  " + seconds + "s";
            int width = client.font.width(line);
            int x = (int) instance.xOffset.value();
            graphics.fill(x - 4, y - 3, x + width + 5, y + 11, 0xD92A1018);
            graphics.text(client.font, line, x, y, 0xFFFF7886, true);
            y += 13;
        }
    }
}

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

public final class PotionEffectsHudModule extends Module {
    private static PotionEffectsHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 300, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 176, 0, 260, 2);
    private final NumberSetting maxEffects = addNumberSetting("Maximum effects", "Limit how many active effects are drawn.", 8, 1, 20, 1);

    public PotionEffectsHudModule() {
        super("Potion Effects HUD", "Lists active status effects, levels, and remaining time.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "potion_effects_hud"),
                PotionEffectsHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        int y = (int) instance.yOffset.value();
        int rendered = 0;
        for (MobEffectInstance effect : client.player.getActiveEffects()) {
            if (rendered >= (int) instance.maxEffects.value()) break;
            String name = Component.translatable(effect.getDescriptionId()).getString();
            String level = effect.getAmplifier() > 0 ? " " + toRoman(effect.getAmplifier() + 1) : "";
            String duration = effect.isInfiniteDuration() ? "∞" : formatDuration(effect.getDuration());
            graphics.text(client.font, name + level + "  " + duration, (int) instance.xOffset.value(), y, 0xFFE6D9A8, true);
            y += 12;
            rendered++;
        }
    }

    private static String formatDuration(int ticks) {
        int seconds = Math.max(0, ticks) / 20;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    private static String toRoman(int level) {
        return switch (level) {
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> Integer.toString(level);
        };
    }
}

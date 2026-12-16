package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public final class TargetHudModule extends Module {
    private static TargetHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal offset from screen center.", 18, -300, 300, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical offset from screen center.", 16, -220, 220, 2);

    public TargetHudModule() {
        super("Target HUD", "Shows the name, health, and distance of the living entity under your crosshair.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "target_hud"),
                TargetHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || client.player == null
                || client.gui.hud.isHidden() || !(client.hitResult instanceof EntityHitResult hit)) {
            return;
        }

        if (!(hit.getEntity() instanceof LivingEntity target)
                || target.isRemoved() || !target.isAlive()) {
            return;
        }

        int panelWidth = 172;
        int panelHeight = 54;
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        int x = Math.max(6, Math.min(screenWidth - panelWidth - 6, screenWidth / 2 + (int) instance.xOffset.value()));
        int y = Math.max(6, Math.min(screenHeight - panelHeight - 6, screenHeight / 2 + (int) instance.yOffset.value()));

        float health = Math.max(0.0F, target.getHealth());
        float maxHealth = Math.max(1.0F, target.getMaxHealth());
        float ratio = Math.max(0.0F, Math.min(1.0F, health / maxHealth));
        int healthColor = ratio <= 0.25F ? 0xFFFF5B68 : ratio <= 0.5F ? 0xFFFFC45B : 0xFF61D6A4;

        graphics.fill(x, y, x + panelWidth, y + panelHeight, 0xE9162233);
        graphics.outline(x, y, panelWidth, panelHeight, 0xFF526783);
        graphics.fill(x, y, x + 3, y + panelHeight, healthColor);

        String name = trim(client, target.getName().getString(), panelWidth - 20);
        graphics.text(client.font, name, x + 10, y + 7, 0xFFF2F6FF, true);
        String healthLine = String.format("%.1f / %.1f HP   ·   %.1fm",
                health, maxHealth, target.distanceTo(client.player));
        graphics.text(client.font, healthLine, x + 10, y + 22, 0xFFB7C5D8, true);

        int barX = x + 10;
        int barY = y + 40;
        int barWidth = panelWidth - 20;
        graphics.fill(barX, barY, barX + barWidth, barY + 6, 0xFF354255);
        if (ratio > 0.0F) {
            graphics.fill(barX, barY, barX + Math.max(1, Math.round(barWidth * ratio)),
                    barY + 6, healthColor);
        }
    }

    private static String trim(Minecraft client, String value, int maxWidth) {
        String result = value;
        while (result.length() > 3 && client.font.width(result) > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        return result.equals(value) ? value : result + "...";
    }
}

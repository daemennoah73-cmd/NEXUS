package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class AttackCooldownHudModule extends Module {
    private static AttackCooldownHudModule instance;

    public AttackCooldownHudModule() {
        super("Attack Cooldown HUD", "Shows your attack recharge percentage.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "attack_cooldown_hud"),
                AttackCooldownHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || !HudModule.isMasterEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        int percent = Math.round(client.player.getAttackStrengthScale(0.0F) * 100.0F);
        String label = "Attack: " + percent + "%";
        int x = (client.getWindow().getGuiScaledWidth() - client.font.width(label)) / 2;
        int y = client.getWindow().getGuiScaledHeight() - 48;
        graphics.text(client.font, label, x, y, 0xFFFFD27A, true);
    }
}

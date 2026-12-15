package dev.nexus.client.module.impl;

import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;

public final class CombatStatusHudModule extends Module {
    private static CombatStatusHudModule instance;
    private final BooleanSetting showCooldown =
            addBooleanSetting("Show attack recharge", "Display your current attack recharge percentage.", true);
    private final BooleanSetting showTarget =
            addBooleanSetting("Show target details", "Display health and distance for the living entity under your crosshair.", true);
    private final NumberSetting xOffset =
            addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 300, 4);
    private final NumberSetting yOffset =
            addNumberSetting("Y offset", "Vertical HUD position.", 140, 0, 220, 4);

    public CombatStatusHudModule() {
        super("Combat Status HUD", "Compact combat readout for attack recharge and your current crosshair target.", ModuleCategory.COMBAT);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "combat_status_hud"),
                CombatStatusHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        int x = (int) instance.xOffset.value();
        int y = (int) instance.yOffset.value();
        int line = 0;

        if (instance.showCooldown.value()) {
            int recharge = Math.round(client.player.getAttackStrengthScale(0.0F) * 100.0F);
            String label = "ATTACK  " + recharge + "%";
            graphics.fill(x - 4, y - 3, x + client.font.width(label) + 5, y + 11, 0xC9161022);
            graphics.text(client.font, label, x, y, recharge >= 100 ? 0xFFB45CFF : 0xFFE0B5FF, true);
            line++;
        }

        if (instance.showTarget.value() && client.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target
                && target != client.player && target.isAlive() && !target.isRemoved()) {
            String name = target.getName().getString();
            if (client.font.width(name) > 120) {
                while (name.length() > 3 && client.font.width(name + "...") > 120) {
                    name = name.substring(0, name.length() - 1);
                }
                name += "...";
            }
            String details = String.format("%s  %.1f HP  %.1fm",
                    name, Math.max(0.0F, target.getHealth()), target.distanceTo(client.player));
            int drawY = y + line * 14;
            graphics.fill(x - 4, drawY - 3, x + client.font.width(details) + 5, drawY + 11, 0xC9161022);
            graphics.text(client.font, details, x, drawY, 0xFFF2E9FF, true);
        }
    }
}

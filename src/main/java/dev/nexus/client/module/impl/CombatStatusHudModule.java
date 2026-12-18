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

        boolean drawCooldown = instance.showCooldown.value();
        LivingEntity target = null;
        if (instance.showTarget.value() && client.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity living
                && living != client.player && living.isAlive() && !living.isRemoved()) {
            target = living;
        }
        if (!drawCooldown && target == null) return;

        String cooldownLabel = drawCooldown
                ? "ATTACK  " + Math.round(client.player.getAttackStrengthScale(0.0F) * 100.0F) + "%" : "";
        String targetLabel = target == null ? "" : String.format("%s  %.1f HP  %.1fm",
                trim(client, target.getName().getString(), 120),
                Math.max(0.0F, target.getHealth()), target.distanceTo(client.player));

        int widestLine = Math.max(drawCooldown ? client.font.width(cooldownLabel) : 0,
                target == null ? 0 : client.font.width(targetLabel));
        int screenWidth = client.getWindow().getGuiScaledWidth();
        int screenHeight = client.getWindow().getGuiScaledHeight();
        int lineCount = (drawCooldown ? 1 : 0) + (target == null ? 0 : 1);
        int x = clamp((int) instance.xOffset.value(), 4,
                Math.max(4, screenWidth - widestLine - 5));
        int y = clamp((int) instance.yOffset.value(), 3,
                Math.max(3, screenHeight - (lineCount - 1) * 14 - 11));

        int line = 0;
        if (drawCooldown) {
            int recharge = Math.round(client.player.getAttackStrengthScale(0.0F) * 100.0F);
            drawLine(graphics, client, cooldownLabel, x, y,
                    recharge >= 100 ? 0xFFB45CFF : 0xFFE0B5FF);
            line++;
        }
        if (target != null) {
            drawLine(graphics, client, targetLabel, x, y + line * 14, 0xFFF2E9FF);
        }
    }

    private static void drawLine(GuiGraphicsExtractor graphics, Minecraft client,
                                 String label, int x, int y, int color) {
        graphics.fill(x - 4, y - 3, x + client.font.width(label) + 5, y + 11, 0xC9161022);
        graphics.text(client.font, label, x, y, color, true);
    }

    private static String trim(Minecraft client, String value, int maxWidth) {
        String result = value;
        while (result.length() > 3 && client.font.width(result + "...") > maxWidth) {
            result = result.substring(0, result.length() - 1);
        }
        return result.equals(value) ? value : result + "...";
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}

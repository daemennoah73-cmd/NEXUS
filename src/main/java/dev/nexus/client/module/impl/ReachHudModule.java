package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class ReachHudModule extends Module {
    private static ReachHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 176, 0, 300, 2);
    private final NumberSetting decimals = addNumberSetting("Decimal places", "Precision used for the displayed distance.", 2, 0, 3, 1);

    public ReachHudModule() {
        super("Reach HUD", "Displays the distance from your eyes to the current crosshair target.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "reach_hud"), ReachHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.hitResult == null || client.gui.hud.isHidden()) return;

        double distance = client.player.getEyePosition().distanceTo(client.hitResult.getLocation());
        int precision = (int) instance.decimals.value();
        String format = "%." + precision + "f";
        String line = "REACH  " + String.format(java.util.Locale.ROOT, format, distance) + "m";
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFBFA6FF, true);
    }
}

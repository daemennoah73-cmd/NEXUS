package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class HealthHudModule extends Module {
    private static HealthHudModule instance;
    private final BooleanSetting showFood = addBooleanSetting("Show food", "Display the hunger line below health.", true);
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 300, 4);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 48, 0, 220, 4);

    public HealthHudModule() {
        super("Health HUD", "Displays your current health and hunger.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "health_hud"), HealthHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || client.player == null || client.gui.hud.isHidden()) return;
        var player = client.player;
        int x = (int) instance.xOffset.value();
        int y = (int) instance.yOffset.value();
        graphics.text(client.font, String.format("Health: %.1f / %.1f", player.getHealth(), player.getMaxHealth()),
                x, y, 0xFFFF7777, true);
        if (instance.showFood.value()) {
            graphics.text(client.font, "Food: " + player.getFoodData().getFoodLevel() + " / 20",
                    x, y + 12, 0xFFFFCC66, true);
        }
    }
}

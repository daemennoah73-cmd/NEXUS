package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class WorldInfoHudModule extends Module {
    private static WorldInfoHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("Right offset", "Distance from the right screen edge.", 8, 0, 300, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 8, 0, 220, 2);

    public WorldInfoHudModule() {
        super("World Info HUD", "Shows your current dimension and weather.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "world_info_hud"),
                WorldInfoHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || client.player == null
                || client.level == null || client.gui.hud.isHidden()) {
            return;
        }

        String dimension = client.level.dimension().toString();
        String weather = client.level.isThundering()
                ? "Thunderstorm"
                : client.level.isRaining() ? "Rain" : "Clear";
        int width = client.getWindow().getGuiScaledWidth();
        String dimensionLine = "Dimension: " + dimension;
        String weatherLine = "Weather: " + weather;
        graphics.text(client.font, dimensionLine,
                width - client.font.width(dimensionLine) - (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFD8C8FF, true);
        graphics.text(client.font, weatherLine,
                width - client.font.width(weatherLine) - (int) instance.xOffset.value(), (int) instance.yOffset.value() + 12, 0xFFE6D9A8, true);
    }
}

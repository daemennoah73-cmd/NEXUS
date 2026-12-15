package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class FoodHudModule extends Module {
    private static FoodHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 300, 4);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 68, 0, 220, 4);

    public FoodHudModule() {
        super("Food HUD", "Displays hunger and saturation values at a glance.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "food_hud"), FoodHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        int food = client.player.getFoodData().getFoodLevel();
        float saturation = client.player.getFoodData().getSaturationLevel();
        String line = String.format(java.util.Locale.ROOT, "FOOD  %d/20   SAT  %.1f", food, saturation);
        int color = food <= 6 ? 0xFFFF7777 : 0xFFE0B5FF;
        int x = (int) instance.xOffset.value();
        int y = (int) instance.yOffset.value();
        graphics.fill(x - 4, y - 3, x + client.font.width(line) + 5, y + 11, 0xC9161022);
        graphics.text(client.font, line, x, y, color, true);
    }
}

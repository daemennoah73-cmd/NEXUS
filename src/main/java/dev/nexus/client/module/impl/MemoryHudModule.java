package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class MemoryHudModule extends Module {
    private static MemoryHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 404, 0, 460, 2);
    private final BooleanSetting showMaximum = addBooleanSetting("Show maximum heap", "Include the maximum Java heap allocation.", true);

    public MemoryHudModule() {
        super("Memory HUD", "Displays Java heap usage to help monitor client memory pressure.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "memory_hud"), MemoryHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        Runtime runtime = Runtime.getRuntime();
        long used = (runtime.totalMemory() - runtime.freeMemory()) / (1024L * 1024L);
        long allocated = runtime.totalMemory() / (1024L * 1024L);
        long maximum = runtime.maxMemory() / (1024L * 1024L);
        String line = "MEMORY  " + used + " / " + allocated + " MB";
        if (instance.showMaximum.value()) line += "  (MAX " + maximum + " MB)";
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFD8C8FF, true);
    }
}

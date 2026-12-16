package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class FpsGraphHudModule extends Module {
    private static FpsGraphHudModule instance;
    private static final int[] SAMPLES = new int[48];
    private static int sampleIndex;
    private static int tickCounter;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Left edge of the graph.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Top edge of the graph.", 352, 0, 420, 2);
    private final NumberSetting graphWidth = addNumberSetting("Graph width", "Width of the FPS history graph.", 144, 96, 240, 12);
    private final NumberSetting graphHeight = addNumberSetting("Graph height", "Height of the FPS history graph.", 42, 24, 80, 2);

    public FpsGraphHudModule() {
        super("FPS Graph HUD", "Plots recent frame-rate samples to help spot performance drops.", ModuleCategory.VISUAL);
        instance = this;
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (instance == null || !instance.isEnabled() || client.player == null) return;
            if (++tickCounter >= 5) {
                tickCounter = 0;
                SAMPLES[sampleIndex] = client.getFps();
                sampleIndex = (sampleIndex + 1) % SAMPLES.length;
            }
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "fps_graph_hud"), FpsGraphHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        int x = (int) instance.xOffset.value();
        int y = (int) instance.yOffset.value();
        int width = (int) instance.graphWidth.value();
        int height = (int) instance.graphHeight.value();
        graphics.fill(x, y, x + width, y + height, 0xC9161022);
        graphics.outline(x, y, width, height, 0xFF60477D);
        int peak = 60;
        for (int sample : SAMPLES) peak = Math.max(peak, sample);
        int barWidth = Math.max(1, width / SAMPLES.length);
        for (int i = 0; i < SAMPLES.length; i++) {
            int value = SAMPLES[(sampleIndex + i) % SAMPLES.length];
            if (value <= 0) continue;
            int barHeight = Math.max(1, Math.min(height - 4, (value * (height - 4)) / peak));
            int left = x + 2 + i * (width - 4) / SAMPLES.length;
            int right = Math.min(x + width - 2, left + barWidth);
            int top = y + height - 2 - barHeight;
            graphics.fill(left, top, right, y + height - 2, value < 30 ? 0xFFFF6878 : value < 60 ? 0xFFFFC45B : 0xFF9B6BFF);
        }
        String label = client.getFps() + " FPS";
        graphics.text(client.font, label, x + 4, y + 3, 0xFFFFFFFF, true);
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class SessionTimerHudModule extends Module {
    private static SessionTimerHudModule instance;
    private static long sessionTicks;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 208, 0, 300, 2);
    private final BooleanSetting resetOnDisconnect = addBooleanSetting("Reset on disconnect", "Reset the timer when leaving a world or server.", true);

    public SessionTimerHudModule() {
        super("Session Timer HUD", "Tracks how long you have been in the current world or server session.", ModuleCategory.VISUAL);
        instance = this;
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                if (instance != null && instance.resetOnDisconnect.value()) sessionTicks = 0L;
                return;
            }
            sessionTicks++;
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "session_timer_hud"), SessionTimerHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        long totalSeconds = sessionTicks / 20L;
        long hours = totalSeconds / 3600L;
        long minutes = (totalSeconds % 3600L) / 60L;
        long seconds = totalSeconds % 60L;
        String line = String.format(java.util.Locale.ROOT, "SESSION  %02d:%02d:%02d", hours, minutes, seconds);
        int x = (int) instance.xOffset.value();
        int y = (int) instance.yOffset.value();
        graphics.text(client.font, line, x, y, 0xFFE0B5FF, true);
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class PingHudModule extends Module {
    private static PingHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 256, 0, 320, 2);

    public PingHudModule() {
        super("Ping HUD", "Displays your current connection latency when connected to a server.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "ping_hud"), PingHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.getConnection() == null || client.gui.hud.isHidden()) return;
        var info = client.getConnection().getPlayerInfo(client.player.getUUID());
        if (info == null) return;
        int ping = Math.max(0, info.getLatency());
        int color = ping < 80 ? 0xFF78D9AE : ping < 160 ? 0xFFFFC45B : 0xFFFF6878;
        String line = "PING  " + ping + " ms";
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), color, true);
    }
}

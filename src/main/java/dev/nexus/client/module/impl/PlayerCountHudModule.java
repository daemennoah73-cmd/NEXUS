package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class PlayerCountHudModule extends Module {
    private static PlayerCountHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 272, 0, 320, 2);

    public PlayerCountHudModule() {
        super("Player Count HUD", "Shows the number of player entities currently loaded in your world.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "player_count_hud"), PlayerCountHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.level == null || client.gui.hud.isHidden()) return;
        int count = client.level.players().size();
        String line = "LOADED PLAYERS  " + count;
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFD8C8FF, true);
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import dev.nexus.client.module.BooleanSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

public final class FpsCounterModule extends Module {
    private static FpsCounterModule instance;
    private final NumberSetting verticalOffset = addNumberSetting("Vertical offset", "Move the FPS readout down from the top edge.", 34, 0, 180, 2);
    private final BooleanSetting showLabel = addBooleanSetting("Show FPS label", "Display the FPS prefix beside the number.", true);

    public FpsCounterModule() {
        super("FPS Counter", "Displays the current client frame rate.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "fps_counter"),
                FpsCounterModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }
        graphics.text(client.font, (instance.showLabel.value() ? "FPS: " : "") + client.getFps(), 8, (int) instance.verticalOffset.value(), 0xFFB45CFF, true);
    }
}

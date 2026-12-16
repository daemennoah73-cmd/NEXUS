package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import java.util.Locale;
import java.util.function.Function;

/** Small, configurable telemetry HUD used by distinct player-information modules. */
public final class InfoHudModule extends Module {
    private final Function<Minecraft, String> value;
    private final NumberSetting x = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 500, 2);
    private final NumberSetting y = addNumberSetting("Y offset", "Vertical HUD position.", 220, 0, 400, 2);

    public InfoHudModule(String name, String description, String id, Function<Minecraft, String> value) {
        super(name, description, ModuleCategory.VISUAL);
        this.value = value;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "info_" + id), this::render);
    }

    private void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (!isEnabled() || !HudModule.isMasterEnabled() || client.player == null
                || client.level == null || client.gui.hud.isHidden()) return;
        String line;
        try {
            line = name() + "  " + value.apply(client);
        } catch (RuntimeException ignored) {
            return;
        }
        graphics.text(client.font, line, (int) x.value(), (int) y.value(), 0xFFBFA6FF, true);
    }

    public static String decimal(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}

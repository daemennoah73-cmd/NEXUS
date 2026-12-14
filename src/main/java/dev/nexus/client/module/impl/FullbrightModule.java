package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class FullbrightModule extends Module {
    private Double previousGamma;
    private final dev.nexus.client.module.NumberSetting gamma =
            addNumberSetting("Brightness", "Gamma level while Fullbright is enabled.", 16, 1, 16, 1);

    public FullbrightModule() {
        super("Fullbright", "Raises the game's gamma while enabled.", ModuleCategory.VISUAL);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options == null) return;
            if (isEnabled()) {
                if (previousGamma == null) previousGamma = client.options.gamma().get();
                client.options.gamma().set(gamma.value());
            } else if (previousGamma != null) {
                client.options.gamma().set(previousGamma);
                previousGamma = null;
            }
        });
    }

    @Override
    protected void onDisable() {
        // The tick callback restores the saved gamma on the next client tick.
    }
}

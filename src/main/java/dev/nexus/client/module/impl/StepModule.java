package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class StepModule extends Module {
    public StepModule() {
        super("Step", "Raises the local step height to climb small ledges more easily.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            client.player.setMaxUpStep(isEnabled() ? 1.0F : 0.6F);
        });
    }

    @Override
    protected void onDisable() {
        // The tick callback also restores the vanilla value on the next client tick.
    }
}

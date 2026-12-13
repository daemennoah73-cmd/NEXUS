package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class CreativeFlightModule extends Module {
    public CreativeFlightModule() {
        super("Creative Flight", "Enables standard flight controls only when the server grants flying ability.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null) return;
            if (client.player.getAbilities().mayfly) {
                client.player.getAbilities().flying = true;
            }
        });
    }
}

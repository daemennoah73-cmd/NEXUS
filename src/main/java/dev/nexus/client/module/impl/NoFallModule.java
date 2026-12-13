package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class NoFallModule extends Module {
    public NoFallModule() {
        super("No Fall", "Resets local fall distance; server-side damage checks may still apply.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (isEnabled() && client.player != null) {
                client.player.fallDistance = 0.0F;
            }
        });
    }
}

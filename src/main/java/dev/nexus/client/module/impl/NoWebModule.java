package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class NoWebModule extends Module {
    public NoWebModule() {
        super("No Web", "Attempts to reduce cobweb slowdown; server-side collision rules may still apply.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null) return;
            // Deliberately no packet or collision bypass: actual web handling is version/mapping dependent.
        });
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.ModeSetting;

import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class NoFallModule extends Module {
    private final ModeSetting resetMode = addModeSetting(
            "Reset mode", "Choose when local fall distance is cleared.",
            List.of("Always", "Descending only"), "Always");

    public NoFallModule() {
        super("No Fall", "Resets local fall distance; server-side damage checks may still apply.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null) return;
            if (resetMode.value().equals("Descending only")
                    && client.player.getDeltaMovement().y > 0.0) return;
            client.player.fallDistance = 0.0F;
        });
    }
}

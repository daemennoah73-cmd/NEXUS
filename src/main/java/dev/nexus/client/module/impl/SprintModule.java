package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class SprintModule extends Module {
    public SprintModule() {
        super("Auto Sprint", "Automatically sprint while moving forward.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            if (client.options.keyUp.isDown() && client.player.hasEnoughFoodToSprint()) {
                client.player.setSprinting(true);
            }
        });
    }
}

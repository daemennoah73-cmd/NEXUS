package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class BunnyHopModule extends Module {
    public BunnyHopModule() {
        super("Bunny Hop", "Automatically chain jumps while moving.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null
                    || !MovementMath.hasDirection(client) || client.player.isInWater()) return;
            if (client.player.onGround()) client.player.jumpFromGround();
        });
    }
}

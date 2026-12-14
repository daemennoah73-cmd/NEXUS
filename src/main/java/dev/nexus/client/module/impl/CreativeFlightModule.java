package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.player.Player;

public final class CreativeFlightModule extends Module {
    private Player trackedPlayer;
    private boolean previousFlying;
    private boolean capturedFlyingState;

    public CreativeFlightModule() {
        super("Creative Flight", "Enables standard flight controls only when the server grants flying ability.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (trackedPlayer != client.player) {
                restoreFlyingState();
                trackedPlayer = client.player;
            }

            if (!isEnabled()) {
                restoreFlyingState();
                return;
            }

            if (trackedPlayer == null) return;

            var abilities = trackedPlayer.getAbilities();
            if (!capturedFlyingState) {
                previousFlying = abilities.flying;
                capturedFlyingState = true;
            }

            if (abilities.mayfly) {
                abilities.flying = true;
            }
        });
    }

    private void restoreFlyingState() {
        if (trackedPlayer != null && capturedFlyingState) {
            var abilities = trackedPlayer.getAbilities();
            if (abilities.mayfly) {
                abilities.flying = previousFlying;
            }
        }
        capturedFlyingState = false;
    }

    @Override
    protected void onDisable() {
        restoreFlyingState();
    }
}

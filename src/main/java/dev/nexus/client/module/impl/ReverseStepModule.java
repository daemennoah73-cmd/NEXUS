package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class ReverseStepModule extends Module {
    private static final double STEP_DOWN_SPEED = -0.32;

    public ReverseStepModule() {
        super("Reverse Step", "Speeds up descent when leaving a ledge.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.player.onGround()
                    || client.player.isInWater() || client.player.isPassenger()
                    || client.player.isFallFlying()) {
                return;
            }

            Vec3 velocity = client.player.getDeltaMovement();
            if (velocity.y < 0.0 && velocity.y > STEP_DOWN_SPEED) {
                client.player.setDeltaMovement(velocity.x, STEP_DOWN_SPEED, velocity.z);
            }
        });
    }
}

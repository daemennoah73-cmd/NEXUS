package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class FastFallModule extends Module {
    private static final double FALL_MULTIPLIER = 1.18;
    private static final double MAX_FALL_SPEED = -2.5;

    public FastFallModule() {
        super("Fast Fall", "Accelerates downward while airborne; server validation may limit it.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.player.onGround()
                    || client.player.isInWater() || client.player.isPassenger()
                    || client.player.isFallFlying()) {
                return;
            }

            Vec3 velocity = client.player.getDeltaMovement();
            if (velocity.y < 0.0) {
                client.player.setDeltaMovement(
                        velocity.x, Math.max(velocity.y * FALL_MULTIPLIER, MAX_FALL_SPEED), velocity.z);
            }
        });
    }
}

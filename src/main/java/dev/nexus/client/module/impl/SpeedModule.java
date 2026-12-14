package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class SpeedModule extends Module {
    private static final double GROUND_CAP = 0.30;
    private static final double AIR_CAP = 0.24;
    private static final double ACCELERATION = 0.18;

    public SpeedModule() {
        super("Speed", "Smoothly accelerates horizontal movement while preserving vertical motion.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null
                    || !MovementMath.hasDirection(client) || client.player.isFallFlying()
                    || client.player.isPassenger()) {
                return;
            }

            double[] direction = MovementMath.direction(client);
            double cap = client.player.onGround() ? GROUND_CAP : AIR_CAP;
            Vec3 velocity = client.player.getDeltaMovement();

            double targetX = direction[0] * cap;
            double targetZ = direction[1] * cap;
            double nextX = velocity.x + (targetX - velocity.x) * ACCELERATION;
            double nextZ = velocity.z + (targetZ - velocity.z) * ACCELERATION;

            double horizontalSpeed = Math.sqrt(nextX * nextX + nextZ * nextZ);
            if (horizontalSpeed > cap) {
                double scale = cap / horizontalSpeed;
                nextX *= scale;
                nextZ *= scale;
            }

            client.player.setDeltaMovement(nextX, velocity.y, nextZ);
        });
    }
}

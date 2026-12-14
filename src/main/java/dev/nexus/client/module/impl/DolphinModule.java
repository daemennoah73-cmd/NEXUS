package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class DolphinModule extends Module {
    private static final double SWIM_SPEED = 0.42;
    private static final double ACCELERATION = 0.22;

    public DolphinModule() {
        super("Dolphin", "Smoothly accelerates horizontal movement while swimming.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null
                    || !client.player.isInWater() || client.player.isPassenger()
                    || !MovementMath.hasDirection(client)) {
                return;
            }

            double[] direction = MovementMath.direction(client);
            Vec3 velocity = client.player.getDeltaMovement();
            double currentSpeed = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
            if (currentSpeed > SWIM_SPEED) return;

            double targetX = direction[0] * SWIM_SPEED;
            double targetZ = direction[1] * SWIM_SPEED;
            double nextX = velocity.x + (targetX - velocity.x) * ACCELERATION;
            double nextZ = velocity.z + (targetZ - velocity.z) * ACCELERATION;

            double nextSpeed = Math.sqrt(nextX * nextX + nextZ * nextZ);
            if (nextSpeed > SWIM_SPEED) {
                double scale = SWIM_SPEED / nextSpeed;
                nextX *= scale;
                nextZ *= scale;
            }

            client.player.setDeltaMovement(nextX, velocity.y, nextZ);
        });
    }
}

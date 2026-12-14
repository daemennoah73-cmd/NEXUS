package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class FlightModule extends Module {
    private static final double HORIZONTAL_SPEED = 0.45;
    private static final double VERTICAL_SPEED = 0.38;
    private static final double ACCELERATION = 0.35;

    public FlightModule() {
        super("Flight", "Smooth directional flight with separate vertical controls.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null
                    || client.player.isPassenger() || client.player.isFallFlying()) {
                return;
            }

            double[] direction = MovementMath.direction(client);
            double targetX = direction[0] * HORIZONTAL_SPEED;
            double targetZ = direction[1] * HORIZONTAL_SPEED;
            double targetY = (client.options.keyJump.isDown() ? VERTICAL_SPEED : 0.0)
                    - (client.options.keyShift.isDown() ? VERTICAL_SPEED : 0.0);

            Vec3 velocity = client.player.getDeltaMovement();
            double nextX = velocity.x + (targetX - velocity.x) * ACCELERATION;
            double nextY = velocity.y + (targetY - velocity.y) * ACCELERATION;
            double nextZ = velocity.z + (targetZ - velocity.z) * ACCELERATION;

            client.player.setDeltaMovement(nextX, nextY, nextZ);
            client.player.fallDistance = 0.0F;
        });
    }
}

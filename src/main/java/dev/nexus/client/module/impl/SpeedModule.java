package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class SpeedModule extends Module {
    private final NumberSetting groundSpeed =
            addNumberSetting("Ground speed", "Horizontal speed cap while grounded.", 0.30, 0.10, 0.60, 0.05);
    private final NumberSetting airSpeed =
            addNumberSetting("Air speed", "Horizontal speed cap while airborne.", 0.24, 0.10, 0.50, 0.02);
    private final NumberSetting acceleration =
            addNumberSetting("Acceleration", "How quickly movement reaches the selected speed.", 0.18, 0.05, 0.50, 0.01);

    public SpeedModule() {
        super("Speed", "Smoothly accelerates horizontal movement while preserving vertical motion.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null
                    || !MovementMath.hasDirection(client) || client.player.isFallFlying()
                    || client.player.isPassenger()) {
                return;
            }

            double[] direction = MovementMath.direction(client);
            double cap = client.player.onGround() ? groundSpeed.value() : airSpeed.value();
            Vec3 velocity = client.player.getDeltaMovement();

            double targetX = direction[0] * cap;
            double targetZ = direction[1] * cap;
            double nextX = velocity.x + (targetX - velocity.x) * acceleration.value();
            double nextZ = velocity.z + (targetZ - velocity.z) * acceleration.value();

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

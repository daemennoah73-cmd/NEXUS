package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.NumberSetting;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class DolphinModule extends Module {
    private final NumberSetting swimSpeed =
            addNumberSetting("Swim speed", "Maximum horizontal swimming speed.", 0.42, 0.20, 0.80, 0.02);
    private final NumberSetting acceleration =
            addNumberSetting("Acceleration", "How quickly swimming reaches the target speed.", 0.22, 0.05, 0.60, 0.01);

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
            if (currentSpeed > swimSpeed.value()) return;

            double targetX = direction[0] * swimSpeed.value();
            double targetZ = direction[1] * swimSpeed.value();
            double nextX = velocity.x + (targetX - velocity.x) * acceleration.value();
            double nextZ = velocity.z + (targetZ - velocity.z) * acceleration.value();

            double nextSpeed = Math.sqrt(nextX * nextX + nextZ * nextZ);
            if (nextSpeed > swimSpeed.value()) {
                double scale = swimSpeed.value() / nextSpeed;
                nextX *= scale;
                nextZ *= scale;
            }

            client.player.setDeltaMovement(nextX, velocity.y, nextZ);
        });
    }
}

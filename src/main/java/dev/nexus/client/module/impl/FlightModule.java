package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class FlightModule extends Module {
    private final NumberSetting horizontalSpeed =
            addNumberSetting("Horizontal speed", "Forward and sideways flight speed.", 0.45, 0.10, 1.20, 0.05);
    private final NumberSetting verticalSpeed =
            addNumberSetting("Vertical speed", "Ascending and descending flight speed.", 0.38, 0.10, 1.00, 0.02);
    private final NumberSetting responsiveness =
            addNumberSetting("Responsiveness", "How quickly flight responds to input.", 0.35, 0.05, 1.00, 0.05);

    public FlightModule() {
        super("Flight", "Smooth directional flight with separate vertical controls.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null
                    || client.player.isPassenger() || client.player.isFallFlying()) {
                return;
            }

            double[] direction = MovementMath.direction(client);
            double horizontal = horizontalSpeed.value();
            double vertical = verticalSpeed.value();
            double response = responsiveness.value();
            double targetX = direction[0] * horizontal;
            double targetZ = direction[1] * horizontal;
            double targetY = (client.options.keyJump.isDown() ? vertical : 0.0)
                    - (client.options.keyShift.isDown() ? vertical : 0.0);

            Vec3 velocity = client.player.getDeltaMovement();
            double nextX = velocity.x + (targetX - velocity.x) * response;
            double nextY = velocity.y + (targetY - velocity.y) * response;
            double nextZ = velocity.z + (targetZ - velocity.z) * response;

            client.player.setDeltaMovement(nextX, nextY, nextZ);
            client.player.fallDistance = 0.0F;
        });
    }
}

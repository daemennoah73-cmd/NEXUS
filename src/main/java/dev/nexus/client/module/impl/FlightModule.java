package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class FlightModule extends Module {
    public FlightModule() {
        super("Flight", "Creative-style directional flight using client movement input.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            double[] direction = MovementMath.direction(client);
            double speed = 0.45;
            double vertical = 0.0;
            if (client.options.keyJump.isDown()) vertical += speed;
            if (client.options.keyShift.isDown()) vertical -= speed;
            client.player.setDeltaMovement(new Vec3(
                    direction[0] * speed, vertical, direction[1] * speed));
            client.player.fallDistance = 0.0F;
        });
    }
}

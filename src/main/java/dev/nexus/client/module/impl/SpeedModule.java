package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class SpeedModule extends Module {
    public SpeedModule() {
        super("Speed", "Boosts horizontal movement while walking.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            if (!MovementMath.hasDirection(client)) return;
            Vec3 velocity = client.player.getDeltaMovement();
            double[] direction = MovementMath.direction(client);
            double boost = client.player.isOnGround() ? 0.13 : 0.055;
            client.player.setDeltaMovement(new Vec3(
                    velocity.x + direction[0] * boost,
                    velocity.y,
                    velocity.z + direction[1] * boost));
        });
    }
}

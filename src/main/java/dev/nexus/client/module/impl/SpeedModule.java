package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class SpeedModule extends Module {
    public SpeedModule() {
        super("Speed", "Maintains a boosted horizontal movement speed.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null
                    || !MovementMath.hasDirection(client)) return;
            double[] direction = MovementMath.direction(client);
            double target = client.player.onGround() ? 0.34 : 0.24;
            Vec3 velocity = client.player.getDeltaMovement();
            client.player.setDeltaMovement(new Vec3(
                    direction[0] * target, velocity.y, direction[1] * target));
        });
    }
}

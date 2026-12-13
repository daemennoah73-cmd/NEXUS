package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class WallClimbModule extends Module {
    public WallClimbModule() {
        super("Wall Climb", "Applies a controlled upward push while moving into a wall.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            if (!client.player.horizontalCollision || !MovementMath.hasDirection(client)) return;
            Vec3 velocity = client.player.getDeltaMovement();
            client.player.setDeltaMovement(velocity.x, Math.max(velocity.y, 0.12), velocity.z);
        });
    }
}

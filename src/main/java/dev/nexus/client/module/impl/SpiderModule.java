package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class SpiderModule extends Module {
    public SpiderModule() {
        super("Spider", "Helps the player climb when pressed against a wall.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            if (client.player.horizontalCollision && MovementMath.hasDirection(client)) {
                Vec3 velocity = client.player.getDeltaMovement();
                if (velocity.y < 0.18) {
                    client.player.setDeltaMovement(velocity.x, 0.18, velocity.z);
                }
            }
        });
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class SpiderModule extends Module {
    private final NumberSetting climbSpeed = addNumberSetting("Climb speed", "Upward velocity while pushing against a wall.", 0.18, 0.05, 0.35, 0.01);

    public SpiderModule() {
        super("Spider", "Helps the player climb when pressed against a wall.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            if (client.player.horizontalCollision && MovementMath.hasDirection(client)) {
                Vec3 velocity = client.player.getDeltaMovement();
                if (velocity.y < climbSpeed.value()) {
                    client.player.setDeltaMovement(velocity.x, climbSpeed.value(), velocity.z);
                }
            }
        });
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class WallClimbModule extends Module {
    private final NumberSetting climbSpeed = addNumberSetting("Climb speed", "Maximum upward velocity while pressing into a wall.", 0.12, 0.05, 0.35, 0.01);

    public WallClimbModule() {
        super("Wall Climb", "Applies a controlled upward push while moving into a wall.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            if (!client.player.horizontalCollision || !MovementMath.hasDirection(client)) return;
            Vec3 velocity = client.player.getDeltaMovement();
            client.player.setDeltaMovement(velocity.x, Math.max(velocity.y, climbSpeed.value()), velocity.z);
        });
    }
}

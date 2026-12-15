package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class NoSlowModule extends Module {
    private final NumberSetting retainedSpeed = addNumberSetting("Retained speed", "Minimum horizontal speed while using items.", 0.20, 0.05, 0.45, 0.01);

    public NoSlowModule() {
        super("No Slow", "Preserves a modest horizontal movement speed while using items.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null
                    || !client.player.isUsingItem() || !MovementMath.hasDirection(client)) return;
            double[] direction = MovementMath.direction(client);
            Vec3 velocity = client.player.getDeltaMovement();
            double speed = Math.max(retainedSpeed.value(), Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z));
            client.player.setDeltaMovement(direction[0] * speed, velocity.y, direction[1] * speed);
        });
    }
}

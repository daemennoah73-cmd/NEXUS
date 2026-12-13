package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class DolphinModule extends Module {
    public DolphinModule() {
        super("Dolphin", "Improves horizontal movement while swimming.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null
                    || !client.player.isInWater() || !MovementMath.hasDirection(client)) return;
            double[] direction = MovementMath.direction(client);
            Vec3 velocity = client.player.getDeltaMovement();
            client.player.setDeltaMovement(new Vec3(
                    velocity.x + direction[0] * 0.075,
                    velocity.y,
                    velocity.z + direction[1] * 0.075));
        });
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class SwimSpeedModule extends Module {
    public SwimSpeedModule() {
        super("Swim Speed", "Adds horizontal speed while swimming.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || !client.player.isInWater()
                    || !MovementMath.hasDirection(client)) return;
            double[] d = MovementMath.direction(client);
            Vec3 v = client.player.getDeltaMovement();
            client.player.setDeltaMovement(d[0] * 0.32, v.y, d[1] * 0.32);
        });
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class StrafeModule extends Module {
    public StrafeModule() {
        super("Strafe", "Applies directional air-strafe control.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.player.onGround()
                    || !MovementMath.hasDirection(client)) return;
            double[] d = MovementMath.direction(client);
            Vec3 v = client.player.getDeltaMovement();
            double speed = Math.max(0.10, v.horizontalDistance());
            client.player.setDeltaMovement(d[0] * speed, v.y, d[1] * speed);
        });
    }
}

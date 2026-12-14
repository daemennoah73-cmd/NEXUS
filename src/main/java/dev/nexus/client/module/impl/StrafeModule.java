package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.NumberSetting;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class StrafeModule extends Module {
    private final NumberSetting speedMultiplier =
            addNumberSetting("Speed multiplier", "Scales your current horizontal air speed.", 1.0, 0.50, 1.50, 0.05);
    private final NumberSetting responsiveness =
            addNumberSetting("Responsiveness", "How quickly movement aligns with your input.", 0.35, 0.05, 1.00, 0.05);

    public StrafeModule() {
        super("Strafe", "Applies directional air-strafe control.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.player.onGround()
                    || !MovementMath.hasDirection(client)) return;
            double[] d = MovementMath.direction(client);
            Vec3 v = client.player.getDeltaMovement();
            double speed = Math.max(0.10, v.horizontalDistance()) * speedMultiplier.value();
            double targetX = d[0] * speed;
            double targetZ = d[1] * speed;
            double nextX = v.x + (targetX - v.x) * responsiveness.value();
            double nextZ = v.z + (targetZ - v.z) * responsiveness.value();
            client.player.setDeltaMovement(nextX, v.y, nextZ);
        });
    }
}

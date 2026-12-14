package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.NumberSetting;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class SwimSpeedModule extends Module {
    private final NumberSetting swimSpeed =
            addNumberSetting("Swim speed", "Horizontal movement speed while swimming.", 0.32, 0.10, 0.70, 0.02);

    public SwimSpeedModule() {
        super("Swim Speed", "Adds horizontal speed while swimming.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || !client.player.isInWater()
                    || client.player.isPassenger() || !MovementMath.hasDirection(client)) return;
            double[] d = MovementMath.direction(client);
            Vec3 v = client.player.getDeltaMovement();
            client.player.setDeltaMovement(d[0] * swimSpeed.value(), v.y, d[1] * swimSpeed.value());
        });
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class WaterWalkModule extends Module {
    private final NumberSetting surfaceLift = addNumberSetting("Surface lift", "Vertical velocity maintained at the water surface.", 0.0, 0.0, 0.20, 0.01);

    public WaterWalkModule() {
        super("Water Walk", "Provides a small upward lift while swimming at the water surface; server rules may reject it.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || !client.player.isInWater()) return;
            if (client.player.getDeltaMovement().y < 0.0) {
                Vec3 velocity = client.player.getDeltaMovement();
                client.player.setDeltaMovement(velocity.x, surfaceLift.value(), velocity.z);
            }
        });
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class BoatFlyModule extends Module {
    public BoatFlyModule() {
        super("Boat Fly", "Adds vertical control and gentle lift while riding a boat.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            Entity vehicle = client.player.getVehicle();
            if (vehicle == null) return;
            Vec3 velocity = vehicle.getDeltaMovement();
            double vertical = 0.0;
            if (client.options.keyJump.isDown()) vertical = 0.28;
            if (client.options.keyShift.isDown()) vertical = -0.28;
            vehicle.setDeltaMovement(velocity.x, vertical, velocity.z);
        });
    }
}

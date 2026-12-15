package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class BoatFlyModule extends Module {
    private final NumberSetting verticalSpeed = addNumberSetting("Vertical speed", "Upward and downward boat movement speed.", 0.28, 0.05, 0.80, 0.01);

    public BoatFlyModule() {
        super("Boat Fly", "Adds vertical control and gentle lift while riding a boat.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            Entity vehicle = client.player.getVehicle();
            if (vehicle == null) return;
            Vec3 velocity = vehicle.getDeltaMovement();
            double vertical = 0.0;
            if (client.options.keyJump.isDown()) vertical = verticalSpeed.value();
            if (client.options.keyShift.isDown()) vertical = -verticalSpeed.value();
            vehicle.setDeltaMovement(velocity.x, vertical, velocity.z);
        });
    }
}

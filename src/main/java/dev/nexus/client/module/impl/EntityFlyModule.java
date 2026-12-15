package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class EntityFlyModule extends Module {
    private final NumberSetting verticalSpeed = addNumberSetting("Vertical speed", "Vertical movement speed for the ridden entity.", 0.25, 0.05, 0.75, 0.01);

    public EntityFlyModule() {
        super("Entity Fly", "Applies vertical movement control to the entity you are riding.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            Entity vehicle = client.player.getVehicle();
            if (vehicle == null) return;
            Vec3 velocity = vehicle.getDeltaMovement();
            double vertical = client.options.keyJump.isDown() ? verticalSpeed.value()
                    : client.options.keyShift.isDown() ? -verticalSpeed.value() : velocity.y;
            vehicle.setDeltaMovement(velocity.x, vertical, velocity.z);
        });
    }
}

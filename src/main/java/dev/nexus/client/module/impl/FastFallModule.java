package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class FastFallModule extends Module {
    private final NumberSetting multiplier =
            addNumberSetting("Fall multiplier", "Downward acceleration multiplier.", 1.20, 1.05, 1.60, 0.05);
    private final NumberSetting maxFallSpeed =
            addNumberSetting("Maximum fall speed", "Terminal downward velocity limit.", -2.5, -6.0, -1.0, 0.25);

    public FastFallModule() {
        super("Fast Fall", "Accelerates downward while airborne; server validation may limit it.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.player.onGround()
                    || client.player.isInWater() || client.player.isPassenger()
                    || client.player.isFallFlying()) {
                return;
            }

            Vec3 velocity = client.player.getDeltaMovement();
            if (velocity.y < 0.0) {
                client.player.setDeltaMovement(
                        velocity.x, Math.max(velocity.y * multiplier.value(), maxFallSpeed.value()), velocity.z);
            }
        });
    }
}

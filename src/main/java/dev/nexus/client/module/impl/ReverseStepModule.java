package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class ReverseStepModule extends Module {
    public ReverseStepModule() {
        super("Reverse Step", "Speeds up descent when leaving a ledge.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.player.onGround()
                    || client.player.isInWater() || client.player.getDeltaMovement().y >= 0) return;
            Vec3 v = client.player.getDeltaMovement();
            if (v.y > -0.18) client.player.setDeltaMovement(v.x, -0.32, v.z);
        });
    }
}

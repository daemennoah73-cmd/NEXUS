package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class FastFallModule extends Module {
    public FastFallModule() {
        super("Fast Fall", "Accelerate downward while airborne; server validation may limit it.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.player.onGround()) return;
            Vec3 v = client.player.getDeltaMovement();
            if (v.y < 0) client.player.setDeltaMovement(v.x, Math.max(v.y * 1.18, -2.5), v.z);
        });
    }
}

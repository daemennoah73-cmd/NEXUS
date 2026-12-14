package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class AntiKnockbackModule extends Module {
    public AntiKnockbackModule() {
        super("Anti Knockback", "Reduces local velocity while recently hurt; servers may correct the result.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.player.hurtTime <= 0) return;
            Vec3 velocity = client.player.getDeltaMovement();
            client.player.setDeltaMovement(velocity.x * 0.35, velocity.y, velocity.z * 0.35);
        });
    }
}

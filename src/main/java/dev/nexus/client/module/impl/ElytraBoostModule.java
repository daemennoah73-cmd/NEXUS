package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.NumberSetting;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class ElytraBoostModule extends Module {
    private final NumberSetting boostStrength =
            addNumberSetting("Boost strength", "Forward velocity added per tick while gliding.", 0.035, 0.005, 0.080, 0.005);

    public ElytraBoostModule() {
        super("Elytra Boost", "Adds a modest horizontal boost while gliding with an elytra.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || !client.player.isFallFlying()) return;
            Vec3 velocity = client.player.getDeltaMovement();
            Vec3 look = client.player.getLookAngle();
            Vec3 horizontalLook = new Vec3(look.x, 0.0, look.z);
            if (horizontalLook.lengthSqr() < 1.0E-6) return;
            Vec3 boost = horizontalLook.normalize().scale(boostStrength.value());
            client.player.setDeltaMovement(velocity.add(boost));
        });
    }
}

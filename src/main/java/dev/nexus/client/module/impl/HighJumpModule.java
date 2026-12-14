package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class HighJumpModule extends Module {
    private boolean jumpWasDown;

    public HighJumpModule() {
        super("High Jump", "Increases the upward impulse of a ground jump.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            boolean jumpDown = client.options.keyJump.isDown();
            if (jumpDown && !jumpWasDown && client.player.onGround()) {
                client.player.setDeltaMovement(client.player.getDeltaMovement().x, 0.72, client.player.getDeltaMovement().z);
                Vec3 velocity = client.player.getDeltaMovement();
                client.player.setDeltaMovement(velocity.x, Math.max(velocity.y, 0.72), velocity.z);
            }
            jumpWasDown = jumpDown;
        });
    }

    @Override
    protected void onDisable() {
        jumpWasDown = false;
    }
}

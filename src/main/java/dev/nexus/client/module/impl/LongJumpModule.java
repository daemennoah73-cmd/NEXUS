package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class LongJumpModule extends Module {
    private boolean jumpWasDown;

    public LongJumpModule() {
        super("Long Jump", "Adds a forward burst when jumping from the ground.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.options == null) return;

            boolean jumpDown = client.options.keyJump.isDown();
            if (!isEnabled()) {
                jumpWasDown = jumpDown;
                return;
            }

            if (jumpDown && !jumpWasDown && client.player.onGround()
                    && !client.player.isInWater() && !client.player.isPassenger()
                    && !client.player.isFallFlying() && MovementMath.hasDirection(client)) {
                double[] direction = MovementMath.direction(client);
                Vec3 velocity = client.player.getDeltaMovement();
                client.player.setDeltaMovement(
                        direction[0] * 1.15, Math.max(velocity.y, 0.48), direction[1] * 1.15);
            }
            jumpWasDown = jumpDown;
        });
    }

    @Override
    protected void onDisable() {
        jumpWasDown = false;
    }
}

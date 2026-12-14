package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.NumberSetting;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class LongJumpModule extends Module {
    private final NumberSetting horizontalBoost =
            addNumberSetting("Horizontal boost", "Forward speed applied when the jump triggers.", 1.15, 0.60, 2.00, 0.05);
    private final NumberSetting verticalBoost =
            addNumberSetting("Vertical boost", "Minimum upward velocity applied when the jump triggers.", 0.48, 0.20, 1.00, 0.04);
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
                        direction[0] * horizontalBoost.value(), Math.max(velocity.y, verticalBoost.value()), direction[1] * horizontalBoost.value());
            }
            jumpWasDown = jumpDown;
        });
    }

    @Override
    protected void onDisable() {
        jumpWasDown = false;
    }
}

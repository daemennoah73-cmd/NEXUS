package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class AirJumpModule extends Module {
    private final NumberSetting jumpVelocity = addNumberSetting("Jump velocity", "Upward velocity for the mid-air jump.", 0.42, 0.20, 0.80, 0.02);
    private boolean jumpWasDown;

    public AirJumpModule() {
        super("Air Jump", "Allows another jump while airborne (server support varies).", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.options == null) return;
            boolean jumpDown = client.options.keyJump.isDown();
            if (!isEnabled()) {
                jumpWasDown = jumpDown;
                return;
            }
            if (jumpDown && !jumpWasDown && !client.player.onGround()
                    && !client.player.isInWater() && !client.player.isPassenger()
                    && !client.player.isFallFlying()) {
                var velocity = client.player.getDeltaMovement();
                client.player.setDeltaMovement(velocity.x, jumpVelocity.value(), velocity.z);
            }
            jumpWasDown = jumpDown;
        });
    }

    @Override
    protected void onDisable() {
        jumpWasDown = false;
    }
}

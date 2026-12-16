package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.phys.Vec3;

public final class HighJumpModule extends Module {
    private final NumberSetting jumpVelocity =
            addNumberSetting("Jump velocity", "Upward velocity applied to a ground jump.", 0.72, 0.45, 1.20, 0.05);
    private boolean jumpWasDown;

    public HighJumpModule() {
        super("High Jump", "Increases the upward impulse of a ground jump.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.options == null) return;
            boolean jumpDown = client.options.keyJump.isDown();
            if (!isEnabled()) {
                jumpWasDown = jumpDown;
                return;
            }
            if (jumpDown && !jumpWasDown && client.player.onGround()
                    && !client.player.isInWater() && !client.player.isPassenger()
                    && !client.player.isFallFlying()) {
                Vec3 velocity = client.player.getDeltaMovement();
                client.player.setDeltaMovement(velocity.x,
                        Math.max(velocity.y, jumpVelocity.value()), velocity.z);
            }
            jumpWasDown = jumpDown;
        });
    }

    @Override
    protected void onDisable() {
        jumpWasDown = false;
    }
}

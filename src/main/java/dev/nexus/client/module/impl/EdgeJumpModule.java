package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class EdgeJumpModule extends Module {
    private final NumberSetting movementThreshold = addNumberSetting("Movement threshold", "Minimum movement needed to trigger an edge jump.", 0.05, 0.01, 0.20, 0.01);

    public EdgeJumpModule() {
        super("Edge Jump", "Automatically jump when moving off a block edge.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            if (client.player.onGround() && MovementMath.hasDirection(client)
                    && !client.player.horizontalCollision
                    && client.player.getDeltaMovement().horizontalDistanceSqr() > movementThreshold.value() * movementThreshold.value()
                    && !client.player.isShiftKeyDown()) {
                var box = client.player.getBoundingBox();
                var below = client.player.level().getBlockState(
                        net.minecraft.core.BlockPos.containing(
                                client.player.getX(), client.player.getY() - 0.08, client.player.getZ()));
                if (below.isAir()) client.player.jumpFromGround();
            }
        });
    }
}

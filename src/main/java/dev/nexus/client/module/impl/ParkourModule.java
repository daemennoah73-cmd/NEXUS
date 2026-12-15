package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class ParkourModule extends Module {
    private final NumberSetting detectionDistance = addNumberSetting("Detection distance", "How far ahead to check for a gap.", 0.35, 0.15, 0.65, 0.05);

    public ParkourModule() {
        super("Parkour", "Auto-jump at the edge of a one-block gap.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null
                    || !client.player.onGround() || !MovementMath.hasDirection(client)
                    || client.player.isShiftKeyDown()) return;
            var p = client.player;
            var ahead = p.position().add(MovementMath.direction(client)[0] * detectionDistance.value(), -0.08,
                    MovementMath.direction(client)[1] * detectionDistance.value());
            if (p.level().getBlockState(net.minecraft.core.BlockPos.containing(ahead)).isAir()) {
                p.jumpFromGround();
            }
        });
    }
}

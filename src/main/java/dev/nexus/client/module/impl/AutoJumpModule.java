package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.BooleanSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class AutoJumpModule extends Module {
    private final BooleanSetting pauseWhileSneaking = addBooleanSetting("Pause while sneaking", "Do not auto-jump while crouching.", true);

    public AutoJumpModule() {
        super("Auto Jump", "Automatically jump while moving on the ground.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (isEnabled() && client.player != null && MovementMath.hasDirection(client)
                    && client.player.onGround() && (!pauseWhileSneaking.value() || !client.player.isShiftKeyDown())
                    && !client.player.isInWater()) client.player.jumpFromGround();
        });
    }
}

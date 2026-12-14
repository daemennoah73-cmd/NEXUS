package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class SprintModule extends Module {
    private final BooleanSetting allDirections =
            addBooleanSetting("All directions", "Allow auto-sprint while moving in any direction.", false);

    public SprintModule() {
        super("Auto Sprint", "Automatically sprint while moving forward.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            boolean movingForward = client.options.keyUp.isDown();
            boolean movingAnyDirection = movingForward || client.options.keyDown.isDown()
                    || client.options.keyLeft.isDown() || client.options.keyRight.isDown();
            if (allDirections.value() ? movingAnyDirection : movingForward) {
                client.player.setSprinting(true);
            }
        });
    }
}

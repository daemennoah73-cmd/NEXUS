package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class SprintModule extends Module {
    private final BooleanSetting allDirections =
            addBooleanSetting("All directions", "Allow auto-sprint while moving in any direction.", false);
    private final BooleanSetting pauseWhileUsingItem =
            addBooleanSetting("Pause while using item", "Do not force sprint while eating, drinking, or using an item.", true);
    private final BooleanSetting requireHunger =
            addBooleanSetting("Require hunger", "Respect the normal hunger requirement for sprinting.", true);
    private final BooleanSetting onlyOnGround =
            addBooleanSetting("Only on ground", "Only activate auto-sprint while grounded.", false);

    public SprintModule() {
        super("Auto Sprint", "Automatically sprint while moving forward.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.options == null) return;
            boolean movingForward = client.options.keyUp.isDown();
            boolean movingAnyDirection = movingForward || client.options.keyDown.isDown()
                    || client.options.keyLeft.isDown() || client.options.keyRight.isDown();
            boolean hasFood = !requireHunger.value() || client.player.getFoodData().getFoodLevel() > 6;
            boolean itemAllowed = !pauseWhileUsingItem.value() || !client.player.isUsingItem();
            boolean groundAllowed = !onlyOnGround.value() || client.player.onGround();
            boolean canAutoSprint = hasFood && itemAllowed && groundAllowed
                    && !client.player.isCrouching() && !client.player.isPassenger();
            boolean movementAllowed = allDirections.value() ? movingAnyDirection : movingForward;
            client.player.setSprinting(canAutoSprint && movementAllowed);
        });
    }
}

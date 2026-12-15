package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class StepModule extends Module {
    private final NumberSetting stepHeight = addNumberSetting("Step height", "Maximum ledge height to step onto.", 1.0, 0.6, 2.5, 0.1);
    private Player trackedPlayer;
    private Double previousStepHeight;

    public StepModule() {
        super("Step", "Raises your step-height attribute to climb small ledges more easily.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (trackedPlayer != client.player) {
                restoreTrackedPlayer();
                trackedPlayer = client.player;
            }

            if (trackedPlayer == null) return;
            AttributeInstance attribute = trackedPlayer.getAttribute(Attributes.STEP_HEIGHT);
            if (attribute == null) return;

            if (isEnabled()) {
                if (previousStepHeight == null) {
                    previousStepHeight = attribute.getBaseValue();
                }
                attribute.setBaseValue(stepHeight.value());
            } else {
                restoreTrackedPlayer();
            }
        });
    }

    private void restoreTrackedPlayer() {
        if (trackedPlayer != null && previousStepHeight != null) {
            AttributeInstance attribute = trackedPlayer.getAttribute(Attributes.STEP_HEIGHT);
            if (attribute != null) {
                attribute.setBaseValue(previousStepHeight);
            }
        }
        previousStepHeight = null;
    }

    @Override
    protected void onDisable() {
        restoreTrackedPlayer();
    }
}

package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class StepModule extends Module {
    private Double previousStepHeight;

    public StepModule() {
        super("Step", "Raises your step-height attribute to climb small ledges more easily.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            var attribute = client.player.getAttribute(Attributes.STEP_HEIGHT);
            if (attribute == null) return;

            if (isEnabled()) {
                if (previousStepHeight == null) {
                    previousStepHeight = attribute.getBaseValue();
                }
                attribute.setBaseValue(1.0);
            } else if (previousStepHeight != null) {
                attribute.setBaseValue(previousStepHeight);
                previousStepHeight = null;
            }
        });
    }

    @Override
    protected void onDisable() {
        // The tick callback restores the saved value on the next client tick.
    }
}

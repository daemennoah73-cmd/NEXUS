package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.NumberSetting;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class AntiKnockbackModule extends Module {
    private final NumberSetting horizontalReduction =
            addNumberSetting("Horizontal multiplier", "Velocity retained on the X/Z axes after a hit.", 0.35, 0.0, 1.0, 0.05);
    private final NumberSetting verticalReduction =
            addNumberSetting("Vertical multiplier", "Velocity retained on the Y axis after a hit.", 0.60, 0.0, 1.0, 0.05);
    private Player trackedPlayer;
    private int previousHurtTime;

    public AntiKnockbackModule() {
        super("Anti Knockback", "Reduces incoming velocity once per hit instead of repeatedly crushing movement.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (trackedPlayer != client.player) {
                trackedPlayer = client.player;
                previousHurtTime = 0;
            }

            if (!isEnabled() || trackedPlayer == null || trackedPlayer.isPassenger()
                    || trackedPlayer.isFallFlying()) {
                previousHurtTime = trackedPlayer == null ? 0 : trackedPlayer.hurtTime;
                return;
            }

            int hurtTime = trackedPlayer.hurtTime;
            if (hurtTime > previousHurtTime) {
                Vec3 velocity = trackedPlayer.getDeltaMovement();
                trackedPlayer.setDeltaMovement(
                        velocity.x * horizontalReduction.value(),
                        velocity.y * verticalReduction.value(),
                        velocity.z * horizontalReduction.value()
                );
            }
            previousHurtTime = hurtTime;
        });
    }

    @Override
    protected void onDisable() {
        previousHurtTime = trackedPlayer == null ? 0 : trackedPlayer.hurtTime;
    }
}

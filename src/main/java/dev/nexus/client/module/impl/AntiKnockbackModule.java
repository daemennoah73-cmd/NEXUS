package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class AntiKnockbackModule extends Module {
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
                        velocity.x * 0.35,
                        velocity.y * 0.60,
                        velocity.z * 0.35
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

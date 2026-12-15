package dev.nexus.client.module.impl;

import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

public final class ShieldBreakerModule extends Module {
    private final BooleanSetting restoreSlot =
            addBooleanSetting("Restore slot", "Return to the previously selected hotbar slot when the target stops blocking.", true);
    private final BooleanSetting requireAttack =
            addBooleanSetting("Require attack input", "Only switch to an axe while the attack button is held.", false);
    private final BooleanSetting includeOffhand =
            addBooleanSetting("Check offhand", "Do not switch if an axe is already held in the offhand.", true);

    private Player trackedPlayer;
    private int previousSlot = -1;
    private int axeSlot = -1;
    private boolean manualOverride;

    public ShieldBreakerModule() {
        super("Shield Breaker", "Selects an axe while the living entity under your crosshair is actively blocking.", ModuleCategory.COMBAT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick(client));
    }

    private void tick(Minecraft client) {
        if (trackedPlayer != client.player) {
            restorePreviousSlot();
            trackedPlayer = client.player;
        }

        if (!isEnabled() || trackedPlayer == null || trackedPlayer.isPassenger()
                || (requireAttack.value() && !client.options.keyAttack.isDown())
                || !(client.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || target.isRemoved() || !target.isAlive() || !target.isBlocking()) {
            restorePreviousSlot();
            return;
        }

        if (axeSlot >= 0) {
            if (trackedPlayer.getInventory().getSelectedSlot() != axeSlot) {
                // Respect a manual hotbar change instead of fighting the player's input.
                previousSlot = -1;
                axeSlot = -1;
                manualOverride = true;
                return;
            } else {
                return;
            }
        }

        if (manualOverride) return;

        if (includeOffhand.value() && axeScore(trackedPlayer.getOffhandItem()) > 0) return;

        int selected = trackedPlayer.getInventory().getSelectedSlot();
        int bestSlot = -1;
        int bestScore = -1;
        for (int slot = 0; slot < 9; slot++) {
            int score = axeScore(trackedPlayer.getInventory().getItem(slot));
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }

        if (bestScore > 0 && bestSlot >= 0 && bestSlot != selected) {
            previousSlot = selected;
            axeSlot = bestSlot;
            trackedPlayer.getInventory().setSelectedSlot(bestSlot);
        }
    }

    private int axeScore(net.minecraft.world.item.ItemStack stack) {
        if (stack.is(net.minecraft.world.item.Items.NETHERITE_AXE)) return 6;
        if (stack.is(net.minecraft.world.item.Items.DIAMOND_AXE)) return 5;
        if (stack.is(net.minecraft.world.item.Items.IRON_AXE)) return 4;
        if (stack.is(net.minecraft.world.item.Items.STONE_AXE)) return 3;
        if (stack.is(net.minecraft.world.item.Items.GOLDEN_AXE)) return 2;
        if (stack.is(net.minecraft.world.item.Items.WOODEN_AXE)) return 1;
        return -1;
    }

    private void restorePreviousSlot() {
        if (trackedPlayer != null && previousSlot >= 0 && axeSlot >= 0
                && trackedPlayer.getInventory().getSelectedSlot() == axeSlot
                && restoreSlot.value()) {
            trackedPlayer.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        axeSlot = -1;
        manualOverride = false;
    }

    @Override
    protected void onDisable() {
        restorePreviousSlot();
    }
}

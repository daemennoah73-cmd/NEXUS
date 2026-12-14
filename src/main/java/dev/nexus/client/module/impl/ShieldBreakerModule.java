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

    private Player trackedPlayer;
    private int previousSlot = -1;
    private int axeSlot = -1;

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
                || !(client.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || target.isRemoved() || !target.isBlocking()) {
            restorePreviousSlot();
            return;
        }

        if (axeSlot >= 0) {
            if (trackedPlayer.getInventory().getSelectedSlot() != axeSlot) {
                // Respect a manual hotbar change instead of fighting the player's input.
                previousSlot = -1;
                axeSlot = -1;
            } else {
                return;
            }
        }

        int selected = trackedPlayer.getInventory().getSelectedSlot();
        for (int slot = 0; slot < 9; slot++) {
            if (isAxe(trackedPlayer.getInventory().getItem(slot))) {
                if (slot != selected) {
                    previousSlot = selected;
                    axeSlot = slot;
                    trackedPlayer.getInventory().setSelectedSlot(slot);
                }
                return;
            }
        }
    }

    private boolean isAxe(net.minecraft.world.item.ItemStack stack) {
        return stack.is(net.minecraft.world.item.Items.WOODEN_AXE)
                || stack.is(net.minecraft.world.item.Items.STONE_AXE)
                || stack.is(net.minecraft.world.item.Items.IRON_AXE)
                || stack.is(net.minecraft.world.item.Items.GOLDEN_AXE)
                || stack.is(net.minecraft.world.item.Items.DIAMOND_AXE)
                || stack.is(net.minecraft.world.item.Items.NETHERITE_AXE);
    }

    private void restorePreviousSlot() {
        if (trackedPlayer != null && previousSlot >= 0 && axeSlot >= 0
                && trackedPlayer.getInventory().getSelectedSlot() == axeSlot
                && restoreSlot.value()) {
            trackedPlayer.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        axeSlot = -1;
    }

    @Override
    protected void onDisable() {
        restorePreviousSlot();
    }
}

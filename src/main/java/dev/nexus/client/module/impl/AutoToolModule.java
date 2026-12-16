package dev.nexus.client.module.impl;

import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class AutoToolModule extends Module {
    private final BooleanSetting restoreSlot = addBooleanSetting(
            "Restore slot", "Return to the previous hotbar slot when you stop mining.", true);
    private final BooleanSetting requireAttack = addBooleanSetting(
            "Require attack", "Only select a tool while the attack button is held.", true);

    private int previousSlot = -1;
    private int toolSlot = -1;
    private boolean manualOverride;

    public AutoToolModule() {
        super("Auto Tool", "Selects the strongest suitable hotbar tool for the block under your crosshair.", ModuleCategory.PLAYER);
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (!isEnabled() || client.player == null || client.level == null || client.options == null
                || (requireAttack.value() && !client.options.keyAttack.isDown())
                || !(client.hitResult instanceof BlockHitResult hit)
                || hit.getType() == HitResult.Type.MISS) {
            restore();
            return;
        }

        var state = client.level.getBlockState(hit.getBlockPos());
        if (state.isAir()) {
            restore();
            return;
        }

        if (toolSlot >= 0 && client.player.getInventory().getSelectedSlot() != toolSlot) {
            previousSlot = -1;
            toolSlot = -1;
            manualOverride = true;
            return;
        }
        if (manualOverride) return;

        int bestSlot = client.player.getInventory().getSelectedSlot();
        float bestSpeed = client.player.getInventory().getItem(bestSlot).getDestroySpeed(state);
        for (int slot = 0; slot < 9; slot++) {
            float speed = client.player.getInventory().getItem(slot).getDestroySpeed(state);
            if (speed > bestSpeed + 0.001F) {
                bestSpeed = speed;
                bestSlot = slot;
            }
        }

        int selected = client.player.getInventory().getSelectedSlot();
        if (bestSlot != selected) {
            if (previousSlot < 0) previousSlot = selected;
            toolSlot = bestSlot;
            client.player.getInventory().setSelectedSlot(bestSlot);
        }
    }

    private void restore() {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && previousSlot >= 0 && toolSlot >= 0
                && client.player.getInventory().getSelectedSlot() == toolSlot && restoreSlot.value()) {
            client.player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        toolSlot = -1;
        manualOverride = false;
    }

    @Override protected void onDisable() { restore(); }
}

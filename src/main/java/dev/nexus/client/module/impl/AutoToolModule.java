package dev.nexus.client.module.impl;

import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class AutoToolModule extends Module {
    private final BooleanSetting restoreSlot = addBooleanSetting(
            "Restore slot", "Return to the previous hotbar slot when you stop mining.", true);
    private final BooleanSetting requireAttack = addBooleanSetting(
            "Require attack", "Only select a tool while the attack button is held.", true);
    private final BooleanSetting protectDurability = addBooleanSetting(
            "Protect durability", "Prefer tools with more remaining durability when possible.", true);
    private final NumberSetting minimumDurability = addNumberSetting(
            "Minimum durability", "Avoid tools at or below this remaining durability percentage.", 12, 1, 50, 1);

    private int previousSlot = -1;
    private int toolSlot = -1;
    private boolean manualOverride;

    public AutoToolModule() {
        super("Auto Tool", "Selects the strongest suitable hotbar tool while avoiding nearly broken tools.", ModuleCategory.PLAYER);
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

        int selectedSlot = client.player.getInventory().getSelectedSlot();
        int bestSafeSlot = protectDurability.value()
                && !hasSafeDurability(client.player.getInventory().getItem(selectedSlot)) ? -1 : selectedSlot;
        float bestSafeSpeed = bestSafeSlot >= 0
                ? client.player.getInventory().getItem(bestSafeSlot).getDestroySpeed(state) : -1.0F;
        int bestAnySlot = selectedSlot;
        float bestAnySpeed = client.player.getInventory().getItem(bestAnySlot).getDestroySpeed(state);

        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = client.player.getInventory().getItem(slot);
            float speed = stack.getDestroySpeed(state);
            if (speed > bestAnySpeed + 0.001F) {
                bestAnySpeed = speed;
                bestAnySlot = slot;
            }

            if (protectDurability.value() && (!hasSafeDurability(stack) || speed <= 1.0F)) continue;
            if (speed > bestSafeSpeed + 0.001F) {
                bestSafeSpeed = speed;
                bestSafeSlot = slot;
            }
        }

        // If every candidate is near breaking, use the fastest available tool rather than no tool.
        int bestSlot = bestSafeSlot >= 0 ? bestSafeSlot : bestAnySlot;
        int selected = client.player.getInventory().getSelectedSlot();
        if (bestSlot != selected) {
            if (previousSlot < 0) previousSlot = selected;
            toolSlot = bestSlot;
            client.player.getInventory().setSelectedSlot(bestSlot);
        }
    }

    private boolean hasSafeDurability(ItemStack stack) {
        if (!stack.isDamageableItem()) return true;
        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        double percent = remaining * 100.0 / stack.getMaxDamage();
        return percent > minimumDurability.value();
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

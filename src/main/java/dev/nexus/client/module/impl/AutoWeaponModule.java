package dev.nexus.client.module.impl;

import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

public final class AutoWeaponModule extends Module {
    private final BooleanSetting restoreSlot = addBooleanSetting(
            "Restore slot", "Return to your previous slot after the target is no longer under your crosshair.", true);
    private final BooleanSetting requireAttack = addBooleanSetting(
            "Require attack", "Only switch while the attack button is held.", true);
    private final BooleanSetting axeAgainstBlocking = addBooleanSetting(
            "Axe vs blocking", "Prefer an axe when the target is actively blocking with a shield.", true);

    private int previousSlot = -1;
    private int weaponSlot = -1;
    private boolean manualOverride;

    public AutoWeaponModule() {
        super("Auto Weapon", "Chooses a strong sword or shield-breaking axe for your current combat target.", ModuleCategory.COMBAT);
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (!isEnabled() || client.player == null || client.options == null
                || (requireAttack.value() && !client.options.keyAttack.isDown())
                || !(client.hitResult instanceof EntityHitResult hit)
                || !(hit.getEntity() instanceof LivingEntity target)
                || !target.isAlive() || target.isRemoved() || target == client.player) {
            restore();
            return;
        }

        if (weaponSlot >= 0 && client.player.getInventory().getSelectedSlot() != weaponSlot) {
            previousSlot = -1;
            weaponSlot = -1;
            manualOverride = true;
            return;
        }
        if (manualOverride) return;

        boolean useAxe = axeAgainstBlocking.value() && target instanceof Player player && player.isBlocking();
        int bestSlot = -1;
        int bestScore = 0;
        for (int slot = 0; slot < 9; slot++) {
            var stack = client.player.getInventory().getItem(slot);
            int score = useAxe ? axeScore(stack) : swordScore(stack);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }

        // If no axe is available for a blocking target, still equip the best sword.
        if (bestSlot < 0 && useAxe) {
            for (int slot = 0; slot < 9; slot++) {
                int score = swordScore(client.player.getInventory().getItem(slot));
                if (score > bestScore) {
                    bestScore = score;
                    bestSlot = slot;
                }
            }
        }

        if (bestSlot >= 0 && bestSlot != client.player.getInventory().getSelectedSlot()) {
            if (previousSlot < 0) previousSlot = client.player.getInventory().getSelectedSlot();
            weaponSlot = bestSlot;
            client.player.getInventory().setSelectedSlot(bestSlot);
        }
    }

    private static int swordScore(net.minecraft.world.item.ItemStack stack) {
        if (stack.is(Items.NETHERITE_SWORD)) return 6;
        if (stack.is(Items.DIAMOND_SWORD)) return 5;
        if (stack.is(Items.IRON_SWORD)) return 4;
        if (stack.is(Items.STONE_SWORD)) return 3;
        if (stack.is(Items.GOLDEN_SWORD)) return 2;
        if (stack.is(Items.WOODEN_SWORD)) return 1;
        return 0;
    }

    private static int axeScore(net.minecraft.world.item.ItemStack stack) {
        if (stack.is(Items.NETHERITE_AXE)) return 6;
        if (stack.is(Items.DIAMOND_AXE)) return 5;
        if (stack.is(Items.IRON_AXE)) return 4;
        if (stack.is(Items.STONE_AXE)) return 3;
        if (stack.is(Items.GOLDEN_AXE)) return 2;
        if (stack.is(Items.WOODEN_AXE)) return 1;
        return 0;
    }

    private void restore() {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null && previousSlot >= 0 && weaponSlot >= 0
                && client.player.getInventory().getSelectedSlot() == weaponSlot && restoreSlot.value()) {
            client.player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        weaponSlot = -1;
        manualOverride = false;
    }

    @Override protected void onDisable() { restore(); }
}

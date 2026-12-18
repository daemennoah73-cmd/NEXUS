package dev.nexus.client.module.impl;

import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AutoEatModule extends Module {
    private final NumberSetting hungerThreshold = addNumberSetting(
            "Hunger threshold", "Start eating at or below this food level.", 14, 1, 19, 1);
    private final BooleanSetting preferGoldenCarrots = addBooleanSetting(
            "Prefer golden carrots", "Choose golden carrots over ordinary food when available.", true);

    private int previousSlot = -1;
    private int foodSlot = -1;
    private boolean forcedUse;
    private boolean manualOverride;

    public AutoEatModule() {
        super("Auto Eat", "Automatically eats suitable food from your hotbar when hunger gets low.", ModuleCategory.PLAYER);
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(Minecraft client) {
        if (!isEnabled() || client.player == null || client.options == null || client.player.isCreative()
                || client.player.isSpectator() || client.player.isDeadOrDying()
                || client.player.getFoodData().getFoodLevel() > hungerThreshold.value()) {
            manualOverride = false;
            stop(client);
            return;
        }

        if (manualOverride) return;
        if (foodSlot >= 0 && client.player.getInventory().getSelectedSlot() != foodSlot) {
            // Respect a deliberate hotbar change instead of fighting the player's selection.
            stop(client);
            manualOverride = true;
            return;
        }

        if (client.player.isUsingItem() && !forcedUse) return;
        if (foodSlot < 0) {
            int bestSlot = findFood(client);
            if (bestSlot < 0) return;
            previousSlot = client.player.getInventory().getSelectedSlot();
            foodSlot = bestSlot;
            client.player.getInventory().setSelectedSlot(bestSlot);
        }

        ItemStack held = client.player.getMainHandItem();
        if (!isFood(held)) {
            stop(client);
            return;
        }

        if (!client.options.keyUse.isDown()) {
            client.options.keyUse.setDown(true);
            forcedUse = true;
        }
    }

    private int findFood(Minecraft client) {
        int bestSlot = -1;
        int bestScore = -1;
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = client.player.getInventory().getItem(slot);
            int score = foodScore(stack);
            if (score > bestScore) {
                bestScore = score;
                bestSlot = slot;
            }
        }
        return bestScore < 0 ? -1 : bestSlot;
    }

    private int foodScore(ItemStack stack) {
        if (stack.isEmpty()) return -1;
        if (stack.is(Items.GOLDEN_CARROT)) return preferGoldenCarrots.value() ? 100 : 45;
        if (stack.is(Items.COOKED_BEEF)) return 90;
        if (stack.is(Items.COOKED_PORKCHOP)) return 85;
        if (stack.is(Items.COOKED_MUTTON)) return 75;
        if (stack.is(Items.COOKED_CHICKEN)) return 70;
        if (stack.is(Items.COOKED_RABBIT)) return 68;
        if (stack.is(Items.COOKED_SALMON)) return 68;
        if (stack.is(Items.COOKED_COD)) return 62;
        if (stack.is(Items.BAKED_POTATO)) return 60;
        if (stack.is(Items.PUMPKIN_PIE)) return 55;
        if (stack.is(Items.BREAD)) return 50;
        if (stack.is(Items.MUSHROOM_STEW) || stack.is(Items.RABBIT_STEW)
                || stack.is(Items.BEETROOT_SOUP)) return 65;
        if (stack.is(Items.CARROT)) return 35;
        if (stack.is(Items.APPLE) || stack.is(Items.CHORUS_FRUIT)) return 30;
        if (stack.is(Items.HONEY_BOTTLE)) return 30;
        if (stack.is(Items.GOLDEN_APPLE)) return 25;
        if (stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES)) return 20;
        if (stack.is(Items.MELON_SLICE)) return 18;
        if (stack.is(Items.DRIED_KELP)) return 10;
        return -1;
    }

    private boolean isFood(ItemStack stack) { return foodScore(stack) >= 0; }

    private void stop(Minecraft client) {
        if (forcedUse && client.options != null) client.options.keyUse.setDown(false);
        forcedUse = false;
        if (client.player != null && previousSlot >= 0 && foodSlot >= 0
                && client.player.getInventory().getSelectedSlot() == foodSlot) {
            client.player.getInventory().setSelectedSlot(previousSlot);
        }
        previousSlot = -1;
        foodSlot = -1;
    }

    @Override protected void onDisable() {
        manualOverride = false;
        stop(Minecraft.getInstance());
    }
}

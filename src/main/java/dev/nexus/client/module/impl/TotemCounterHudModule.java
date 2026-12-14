package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class TotemCounterHudModule extends Module {
    private static TotemCounterHudModule instance;

    public TotemCounterHudModule() {
        super("Totem Counter", "Counts Totems of Undying in your inventory and off-hand.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "totem_counter_hud"),
                TotemCounterHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        int count = 0;
        for (ItemStack stack : client.player.getInventory().getNonEquipmentItems()) {
            if (stack.is(Items.TOTEM_OF_UNDYING)) {
                count += stack.getCount();
            }
        }

        ItemStack offhand = client.player.getItemBySlot(EquipmentSlot.OFFHAND);
        if (offhand.is(Items.TOTEM_OF_UNDYING)) {
            count += offhand.getCount();
        }

        String label = "Totems: " + count;
        int x = client.getWindow().getGuiScaledWidth() - client.font.width(label) - 12;
        graphics.fill(x - 6, 34, x + client.font.width(label) + 6, 48, 0xB91B2A3D);
        graphics.text(client.font, label, x, 37,
                count == 0 ? 0xFFFF7777 : 0xFFFFD98A, true);
    }
}

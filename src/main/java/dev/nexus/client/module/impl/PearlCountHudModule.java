package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class PearlCountHudModule extends Module {
    private static PearlCountHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 368, 0, 420, 2);

    public PearlCountHudModule() {
        super("Pearl Count HUD", "Counts Ender Pearls in your inventory, hotbar, and offhand.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "pearl_count_hud"), PearlCountHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        int count = 0;
        for (ItemStack stack : client.player.getInventory().getNonEquipmentItems()) {
            if (stack.is(Items.ENDER_PEARL)) count += stack.getCount();
        }
        ItemStack offhand = client.player.getItemBySlot(EquipmentSlot.OFFHAND);
        if (offhand.is(Items.ENDER_PEARL)) count += offhand.getCount();
        String line = "PEARLS  " + count;
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(),
                count == 0 ? 0xFFFF7886 : 0xFFD8C8FF, true);
    }
}

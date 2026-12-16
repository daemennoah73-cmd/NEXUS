package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class GoldenAppleCountHudModule extends Module {
    private static GoldenAppleCountHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 384, 0, 440, 2);
    private final BooleanSetting includeEnchanted = addBooleanSetting("Include enchanted", "Count enchanted golden apples together with regular golden apples.", true);

    public GoldenAppleCountHudModule() {
        super("Golden Apple Count HUD", "Counts golden apples carried in your inventory and offhand.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "golden_apple_count_hud"), GoldenAppleCountHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        int count = 0;
        for (ItemStack stack : client.player.getInventory().getNonEquipmentItems()) count += countStack(stack);
        count += countStack(client.player.getItemBySlot(EquipmentSlot.OFFHAND));
        String line = "GOLDEN APPLES  " + count;
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(),
                count == 0 ? 0xFFFF7886 : 0xFFFFD98A, true);
    }

    private static int countStack(ItemStack stack) {
        if (stack.is(Items.GOLDEN_APPLE)) return stack.getCount();
        if (instance.includeEnchanted.value() && stack.is(Items.ENCHANTED_GOLDEN_APPLE)) return stack.getCount();
        return 0;
    }
}

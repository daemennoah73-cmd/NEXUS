package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public final class BlockCountHudModule extends Module {
    private static BlockCountHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 320, 0, 360, 2);
    private final BooleanSetting showZero = addBooleanSetting("Show when empty", "Keep the counter visible when no blocks are carried.", true);

    public BlockCountHudModule() {
        super("Block Count HUD", "Counts all placeable block items in your inventory and hotbar.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "block_count_hud"), BlockCountHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        int count = 0;
        for (ItemStack stack : client.player.getInventory().getNonEquipmentItems()) {
            if (stack.getItem() instanceof BlockItem) count += stack.getCount();
        }
        if (count == 0 && !instance.showZero.value()) return;
        String line = "BLOCKS  " + count;
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFD8C8FF, true);
    }
}

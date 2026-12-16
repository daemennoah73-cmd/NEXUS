package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import java.util.List;

public final class InventoryStatusHudModule extends Module {
    private static InventoryStatusHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 416, 0, 460, 2);

    public InventoryStatusHudModule() {
        super("Inventory Status HUD", "Shows occupied and free slots in your main inventory and hotbar.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "inventory_status_hud"), InventoryStatusHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        List<ItemStack> items = client.player.getInventory().getNonEquipmentItems();
        int occupied = 0;
        for (ItemStack stack : items) if (!stack.isEmpty()) occupied++;
        int total = items.size();
        int free = Math.max(0, total - occupied);
        String line = "INVENTORY  " + occupied + "/" + total + "  ·  " + free + " FREE";
        int color = free <= 2 ? 0xFFFF7886 : 0xFFD8C8FF;
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), color, true);
    }
}

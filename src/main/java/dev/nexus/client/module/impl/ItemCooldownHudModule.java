package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class ItemCooldownHudModule extends Module {
    private static ItemCooldownHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 240, 0, 300, 2);
    private final BooleanSetting showItemName = addBooleanSetting("Show item name", "Include the held item's display name.", true);

    public ItemCooldownHudModule() {
        super("Item Cooldown HUD", "Displays the active cooldown of your main-hand item.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "item_cooldown_hud"), ItemCooldownHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        ItemStack held = client.player.getMainHandItem();
        if (held.isEmpty()) return;
        float cooldown = client.player.getCooldowns().getCooldownPercent(held, 0.0F);
        if (cooldown <= 0.0F) return;
        int remaining = Math.round(cooldown * 100.0F);
        String label = instance.showItemName.value() ? held.getHoverName().getString() : "ITEM";
        String line = label + " COOLDOWN  " + remaining + "%";
        int x = (int) instance.xOffset.value();
        int y = (int) instance.yOffset.value();
        int width = client.font.width(line);
        graphics.fill(x - 4, y - 3, x + width + 5, y + 13, 0xC9161022);
        graphics.text(client.font, line, x, y, 0xFFFFC45B, true);
    }
}

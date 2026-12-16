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

public final class ShieldCooldownHudModule extends Module {
    private static ShieldCooldownHudModule instance;
    private final NumberSetting xOffset = addNumberSetting("X offset", "Horizontal HUD position.", 8, 0, 400, 2);
    private final NumberSetting yOffset = addNumberSetting("Y offset", "Vertical HUD position.", 432, 0, 480, 2);

    public ShieldCooldownHudModule() {
        super("Shield Cooldown HUD", "Shows the remaining cooldown when your shield is disabled.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "shield_cooldown_hud"), ShieldCooldownHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.gui.hud.isHidden()) return;
        ItemStack offhand = client.player.getItemBySlot(EquipmentSlot.OFFHAND);
        ItemStack mainhand = client.player.getMainHandItem();
        ItemStack shield = offhand.is(Items.SHIELD) ? offhand : mainhand.is(Items.SHIELD) ? mainhand : ItemStack.EMPTY;
        if (shield.isEmpty()) return;
        float cooldown = client.player.getCooldowns().getCooldownPercent(shield, 0.0F);
        if (cooldown <= 0.0F) return;
        String line = "SHIELD COOLDOWN  " + Math.round(cooldown * 100.0F) + "%";
        graphics.text(client.font, line, (int) instance.xOffset.value(), (int) instance.yOffset.value(), 0xFFFFC45B, true);
    }
}

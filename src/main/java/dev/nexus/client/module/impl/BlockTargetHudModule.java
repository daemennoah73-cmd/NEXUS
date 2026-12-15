package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.BlockHitResult;

public final class BlockTargetHudModule extends Module {
    private static BlockTargetHudModule instance;
    private final NumberSetting maxDistance = addNumberSetting("Maximum distance", "Hide block details beyond this distance.", 6, 1, 12, 1);

    public BlockTargetHudModule() {
        super("Block Target HUD", "Shows the block name and coordinates under your crosshair.", ModuleCategory.WORLD);
        instance = this;
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("nexus", "block_target_hud"), BlockTargetHudModule::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled()
                || client.player == null || client.level == null || client.gui.hud.isHidden()
                || !(client.hitResult instanceof BlockHitResult hit)) return;
        double distance = client.player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(hit.getBlockPos()));
        if (distance > instance.maxDistance.value() * instance.maxDistance.value()) return;
        String name = client.level.getBlockState(hit.getBlockPos()).getBlock().getName().getString();
        String line = name + "  " + hit.getBlockPos().getX() + " "
                + hit.getBlockPos().getY() + " " + hit.getBlockPos().getZ();
        int x = 8;
        int y = client.getWindow().getGuiScaledHeight() - 42;
        graphics.fill(x - 4, y - 3, x + client.font.width(line) + 5, y + 11, 0xC9161022);
        graphics.text(client.font, line, x, y, 0xFFF2E9FF, true);
    }
}

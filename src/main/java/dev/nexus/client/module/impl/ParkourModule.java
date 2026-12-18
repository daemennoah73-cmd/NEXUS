package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

public final class ParkourModule extends Module {
    private final NumberSetting detectionDistance = addNumberSetting(
            "Detection distance", "How far beyond your leading edge to check for a gap.", 0.35, 0.15, 0.65, 0.05);

    public ParkourModule() {
        super("Parkour", "Auto-jumps when most of the leading edge of your player bounds reaches a gap.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.level == null || client.options == null
                    || !client.player.onGround() || !MovementMath.hasDirection(client)
                    || client.player.isShiftKeyDown() || client.player.isPassenger()
                    || client.player.isInWater() || client.player.isFallFlying()) return;

            var player = client.player;
            double[] direction = MovementMath.direction(client);
            double dx = direction[0];
            double dz = direction[1];
            AABB box = player.getBoundingBox();
            double halfWidth = (box.maxX - box.minX) * 0.5;
            double halfDepth = (box.maxZ - box.minZ) * 0.5;
            double forwardExtent = Math.abs(dx) * halfWidth + Math.abs(dz) * halfDepth;
            double sideExtent = Math.abs(dz) * halfWidth + Math.abs(dx) * halfDepth;

            double frontX = player.getX() + dx * (forwardExtent + detectionDistance.value());
            double frontZ = player.getZ() + dz * (forwardExtent + detectionDistance.value());
            double sideX = -dz * sideExtent * 0.75;
            double sideZ = dx * sideExtent * 0.75;
            double checkY = box.minY - 0.08;

            int unsupportedSamples = 0;
            if (!hasSupport(client, frontX, checkY, frontZ)) unsupportedSamples++;
            if (!hasSupport(client, frontX + sideX, checkY, frontZ + sideZ)) unsupportedSamples++;
            if (!hasSupport(client, frontX - sideX, checkY, frontZ - sideZ)) unsupportedSamples++;

            if (unsupportedSamples >= 2) player.jumpFromGround();
        });
    }

    private static boolean hasSupport(net.minecraft.client.Minecraft client,
                                      double x, double y, double z) {
        BlockPos below = BlockPos.containing(x, y, z);
        return !client.level.getBlockState(below).isAir();
    }
}

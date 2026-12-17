package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class NoWebModule extends Module {
    private final NumberSetting horizontalSpeed =
            addNumberSetting("Horizontal speed", "Horizontal movement target while inside cobwebs.", 0.16, 0.05, 0.40, 0.01);
    private final NumberSetting verticalSpeed =
            addNumberSetting("Vertical speed", "Vertical movement while jumping or sneaking in cobwebs.", 0.12, 0.05, 0.30, 0.01);

    public NoWebModule() {
        super("No Web", "Reduces local cobweb slowdown with configurable movement; server collision rules may still apply.", ModuleCategory.MOVEMENT);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() || client.player == null || client.level == null || client.options == null
                    || !intersectsCobweb(client.player.getBoundingBox(), client)
                    || client.player.isPassenger() || client.player.isFallFlying()) return;

            double[] direction = MovementMath.direction(client);
            Vec3 velocity = client.player.getDeltaMovement();
            boolean hasInput = MovementMath.hasDirection(client);
            double x = hasInput ? direction[0] * horizontalSpeed.value() : velocity.x;
            double z = hasInput ? direction[1] * horizontalSpeed.value() : velocity.z;
            double y = client.options.keyJump.isDown() ? verticalSpeed.value()
                    : client.options.keyShift.isDown() ? -verticalSpeed.value() : velocity.y;
            client.player.setDeltaMovement(x, y, z);
        });
    }

    private static boolean intersectsCobweb(AABB box, net.minecraft.client.Minecraft client) {
        int minX = BlockPos.containing(box.minX, box.minY, box.minZ).getX();
        int minY = BlockPos.containing(box.minX, box.minY, box.minZ).getY();
        int minZ = BlockPos.containing(box.minX, box.minY, box.minZ).getZ();
        int maxX = BlockPos.containing(box.maxX - 1.0E-5, box.maxY - 1.0E-5, box.maxZ - 1.0E-5).getX();
        int maxY = BlockPos.containing(box.maxX - 1.0E-5, box.maxY - 1.0E-5, box.maxZ - 1.0E-5).getY();
        int maxZ = BlockPos.containing(box.maxX - 1.0E-5, box.maxY - 1.0E-5, box.maxZ - 1.0E-5).getZ();

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (client.level.getBlockState(new BlockPos(x, y, z)).is(Blocks.COBWEB)) return true;
                }
            }
        }
        return false;
    }
}

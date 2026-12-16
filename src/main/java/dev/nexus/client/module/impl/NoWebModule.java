package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.level.block.Blocks;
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
                    || !client.level.getBlockState(client.player.blockPosition()).is(Blocks.COBWEB)
                    || client.player.isPassenger() || client.player.isFallFlying()) return;

            double[] direction = MovementMath.direction(client);
            Vec3 velocity = client.player.getDeltaMovement();
            double x = direction[0] * horizontalSpeed.value();
            double z = direction[1] * horizontalSpeed.value();
            double y = client.options.keyJump.isDown() ? verticalSpeed.value()
                    : client.options.keyShift.isDown() ? -verticalSpeed.value() : velocity.y;
            client.player.setDeltaMovement(x, y, z);
        });
    }
}

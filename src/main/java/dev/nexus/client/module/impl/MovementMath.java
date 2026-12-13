package dev.nexus.client.module.impl;

import net.minecraft.client.Minecraft;

final class MovementMath {
    private MovementMath() {}

    static boolean hasDirection(Minecraft client) {
        return client.options.keyUp.isDown() || client.options.keyDown.isDown()
                || client.options.keyLeft.isDown() || client.options.keyRight.isDown();
    }

    static double[] direction(Minecraft client) {
        double forward = (client.options.keyUp.isDown() ? 1.0 : 0.0)
                - (client.options.keyDown.isDown() ? 1.0 : 0.0);
        double strafe = (client.options.keyLeft.isDown() ? 1.0 : 0.0)
                - (client.options.keyRight.isDown() ? 1.0 : 0.0);
        double length = Math.sqrt(forward * forward + strafe * strafe);
        if (length > 0.0) {
            forward /= length;
            strafe /= length;
        }
        double yaw = Math.toRadians(client.player.getYRot());
        double sin = Math.sin(yaw);
        double cos = Math.cos(yaw);
        return new double[] { -sin * forward + cos * strafe, cos * forward + sin * strafe };
    }
}

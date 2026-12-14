package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

public final class TracersModule extends Module {
    private static TracersModule instance;
    private static final double MAX_DISTANCE_SQUARED = 48.0 * 48.0;

    public TracersModule() {
        super("Tracers", "Draws bright lines from your eye position to nearby living entities, including invisible ones.", ModuleCategory.VISUAL);
        instance = this;
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> render());
    }

    private static void render() {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || client.player == null || client.level == null) {
            return;
        }

        var start = client.player.getEyePosition();
        for (Entity entity : client.level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity living) || entity == client.player || entity.isRemoved()
                    || !living.isAlive() || client.player.distanceToSqr(entity) > MAX_DISTANCE_SQUARED) {
                continue;
            }

            int color = entity.isInvisible() ? 0xFFB58CFF
                    : entity instanceof Player ? 0xFF45C8FF
                    : entity instanceof Monster ? 0xFFFF626E
                    : 0xFF67DDA8;
            var end = entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0);
            Gizmos.line(start, end, color, 2.0F).setAlwaysOnTop();
        }
    }
}

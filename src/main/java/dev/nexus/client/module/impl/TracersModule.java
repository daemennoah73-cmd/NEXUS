package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

public final class TracersModule extends Module {
    private static TracersModule instance;
    private static final double MAX_DISTANCE_SQUARED = 64.0 * 64.0;

    public TracersModule() {
        super("Tracers", "Draws lines from your view to nearby players and mobs.", ModuleCategory.VISUAL);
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
            if (entity == client.player || entity.isRemoved()
                    || client.player.distanceToSqr(entity) > MAX_DISTANCE_SQUARED) {
                continue;
            }

            int color = entity instanceof Player ? 0xFF40CFFF
                    : entity instanceof Monster ? 0xFFFF5555
                    : 0xFF55DD88;
            var end = entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0);
            GizmoDrawing.line(start, end, color);
        }
    }
}

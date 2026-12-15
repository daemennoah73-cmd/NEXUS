package dev.nexus.client.module.impl;

import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.ModeSetting;
import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;

import java.util.List;

public final class EntityEspModule extends Module {
    private static EntityEspModule instance;
    private final NumberSetting range =
            addNumberSetting("Render range", "Maximum distance for ESP markers.", 48, 8, 128, 8);
    private final ModeSetting targets =
            addModeSetting("Target filter", "Choose which living entities receive ESP markers.",
                    List.of("All", "Players", "Hostiles", "Passive"), "All");
    private final BooleanSetting showInvisible =
            addBooleanSetting("Show invisible", "Include invisible living entities.", false);
    private final NumberSetting maxMarkers =
            addNumberSetting("Maximum markers", "Caps rendered entities to reduce per-frame work.", 24, 4, 64, 4);

    public EntityEspModule() {
        super("Entity ESP", "Draws see-through color-coded boxes around selected nearby entities.", ModuleCategory.VISUAL);
        instance = this;
        LevelRenderEvents.BEFORE_GIZMOS.register(context -> render());
    }

    private static void render() {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || client.player == null || client.level == null) {
            return;
        }

        double maxDistanceSquared = instance.range.value() * instance.range.value();
        String filter = instance.targets.value();

        int rendered = 0;
        int markerLimit = (int) instance.maxMarkers.value();
        for (Entity entity : client.level.entitiesForRendering()) {
            if (rendered >= markerLimit) break;
            if (!(entity instanceof LivingEntity living) || entity == client.player || entity.isRemoved()
                    || !living.isAlive() || client.player.distanceToSqr(entity) > maxDistanceSquared
                    || (!instance.showInvisible.value() && entity.isInvisible())) {
                continue;
            }

            boolean player = entity instanceof Player;
            boolean hostile = entity instanceof Monster;
            if (("Players".equals(filter) && !player)
                    || ("Hostiles".equals(filter) && !hostile)
                    || ("Passive".equals(filter) && (player || hostile))) {
                continue;
            }

            int color = entity.isInvisible() ? 0xFFB58CFF
                    : player ? 0xFF45C8FF
                    : hostile ? 0xFFFF626E
                    : 0xFF67DDA8;
            int fillAlpha = entity.isInvisible() ? 0x18000000 : 0x26000000;
            int fill = (color & 0x00FFFFFF) | fillAlpha;
            Gizmos.cuboid(entity.getBoundingBox().inflate(0.035),
                    GizmoStyle.strokeAndFill(color, 2.0F, fill)).setAlwaysOnTop();
            rendered++;
        }
    }
}

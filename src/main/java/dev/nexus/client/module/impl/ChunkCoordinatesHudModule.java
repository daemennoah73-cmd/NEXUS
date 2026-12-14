package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.core.BlockPos;

public final class ChunkCoordinatesHudModule extends Module {
    private static ChunkCoordinatesHudModule instance;

    public ChunkCoordinatesHudModule() {
        super("Chunk Coordinates", "Displays your current chunk X/Z and local block position.", ModuleCategory.VISUAL);
        instance = this;
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("nexus", "chunk_coordinates_hud"),
                ChunkCoordinatesHudModule::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (instance == null || !instance.isEnabled() || !HudModule.isMasterEnabled() || !HudModule.isMasterEnabled() || client.player == null || client.gui.hud.isHidden()) {
            return;
        }

        BlockPos pos = client.player.blockPosition();
        int chunkX = Math.floorDiv(pos.getX(), 16);
        int chunkZ = Math.floorDiv(pos.getZ(), 16);
        int localX = Math.floorMod(pos.getX(), 16);
        int localZ = Math.floorMod(pos.getZ(), 16);
        String line = String.format("Chunk: %d, %d  ·  Local: %d, %d",
                chunkX, chunkZ, localX, localZ);
        graphics.text(client.font, line, 8, 84, 0xFFB7E4C7, true);
    }
}

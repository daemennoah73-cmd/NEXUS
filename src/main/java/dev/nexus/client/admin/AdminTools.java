package dev.nexus.client.admin;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nexus.client.gui.ClickGui;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class AdminTools {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(
                    Identifier.fromNamespaceAndPath("nexus", "general")
            );

    private static final KeyMapping OPEN_ADMIN_TOOLS =
            KeyMappingHelper.registerKeyMapping(
                    new KeyMapping(
                            "key.nexus.open_admin_tools",
                            InputConstants.Type.KEYBOARD,
                            InputConstants.KEY_O,
                            CATEGORY
                    )
            );

    private AdminTools() {}

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_ADMIN_TOOLS.consumeClick()) {
                if (client.player != null && client.getConnection() != null) {
                    ClickGui.markExternalScreenOpen();
                    client.setScreenAndShow(new AdminToolsScreen(null));
                }
            }
        });
    }
}

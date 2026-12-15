package dev.nexus.client.module.impl;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class ZoomModule extends Module {
    private static ZoomModule instance;
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nexus", "visual"));
    private static final KeyMapping ZOOM_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.nexus.zoom", InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_C, CATEGORY));

    private Integer previousFov;
    private final dev.nexus.client.module.NumberSetting zoomFov =
            addNumberSetting("Zoom FOV", "Field of view while holding the zoom key.", 30, 10, 60, 5);

    public ZoomModule() {
        super("Zoom", "Hold C to zoom in; restores your previous field of view when released.", ModuleCategory.VISUAL);
        instance = this;
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options == null) return;
            if (isEnabled() && ZOOM_KEY.isDown()) {
                if (previousFov == null) previousFov = client.options.fov().get();
                client.options.fov().set((int) zoomFov.value());
            } else if (previousFov != null) {
                client.options.fov().set(previousFov);
                previousFov = null;
            }
        });
    }

    public static boolean isZoomKeyDown() {
        return instance != null && instance.isEnabled() && ZOOM_KEY.isDown();
    }

    public static int getRestoreFov(int fallback) {
        return instance != null && instance.previousFov != null
                ? instance.previousFov : fallback;
    }

    public static void setRestoreFov(int fov) {
        if (instance != null && instance.previousFov != null) {
            instance.previousFov = fov;
        }
    }

    @Override
    protected void onDisable() {
        // The tick callback restores the saved FOV on the next client tick.
    }
}

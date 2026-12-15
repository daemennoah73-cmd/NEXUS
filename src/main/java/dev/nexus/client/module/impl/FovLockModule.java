package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class FovLockModule extends Module {
    private Integer previousFov;

    public FovLockModule() {
        super("FOV Lock", "Keeps your field of view at 90 while enabled; Zoom takes priority while held.", ModuleCategory.VISUAL);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options == null) return;
            if (isEnabled()) {
                if (previousFov == null) {
                    previousFov = ZoomModule.getRestoreFov(client.options.fov().get());
                }
                if (!ZoomModule.isZoomKeyDown()) client.options.fov().set(90);
            } else if (previousFov != null) {
                if (ZoomModule.isZoomKeyDown()) {
                    ZoomModule.setRestoreFov(previousFov);
                } else {
                    client.options.fov().set(previousFov);
                }
                previousFov = null;
            }
        });
    }
}

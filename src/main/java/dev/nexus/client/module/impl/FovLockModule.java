package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class FovLockModule extends Module {
    private Integer previousFov;

    public FovLockModule() {
        super("FOV Lock", "Keeps your field of view at 90 while enabled.", ModuleCategory.VISUAL);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options == null) return;
            if (isEnabled()) {
                if (previousFov == null) previousFov = client.options.fov().get();
                client.options.fov().set(90);
            } else if (previousFov != null) {
                client.options.fov().set(previousFov);
                previousFov = null;
            }
        });
    }
}

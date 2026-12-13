package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class NoViewBobbingModule extends Module {
    private Boolean previousValue;

    public NoViewBobbingModule() {
        super("No View Bobbing", "Disables the camera bobbing effect while moving.", ModuleCategory.VISUAL);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options == null) return;
            if (isEnabled()) {
                if (previousValue == null) previousValue = client.options.bobView().get();
                client.options.bobView().set(false);
            } else if (previousValue != null) {
                client.options.bobView().set(previousValue);
                previousValue = null;
            }
        });
    }
}

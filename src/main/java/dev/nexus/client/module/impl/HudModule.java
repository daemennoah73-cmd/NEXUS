package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;

public final class HudModule extends Module {
    private static HudModule instance;

    public HudModule() {
        super("HUD", "Master switch for the NEXUS on-screen interface.", ModuleCategory.VISUAL);
        instance = this;
    }

    public static boolean isMasterEnabled() {
        return instance == null || instance.isEnabled();
    }
}

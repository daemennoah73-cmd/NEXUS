package dev.nexus.client.module.impl;

import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;

public final class HudModule extends Module {
    public HudModule() {
        super("HUD", "Master switch for the NEXUS on-screen interface.", ModuleCategory.RENDER);
    }
}

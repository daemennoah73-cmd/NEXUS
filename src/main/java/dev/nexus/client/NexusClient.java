package dev.nexus.client;

import dev.nexus.client.admin.AdminTools;
import dev.nexus.client.gui.ClickGui;
import dev.nexus.client.module.ModuleRegistry;
import dev.nexus.client.module.impl.HudModule;
import dev.nexus.client.module.impl.SpeedModule;
import dev.nexus.client.module.impl.FlightModule;
import dev.nexus.client.module.impl.LongJumpModule;
import dev.nexus.client.module.impl.AirJumpModule;
import dev.nexus.client.module.impl.DolphinModule;
import dev.nexus.client.module.impl.NoFallModule;
import dev.nexus.client.module.impl.HighJumpModule;
import dev.nexus.client.module.impl.SprintModule;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NexusClient implements ClientModInitializer {
    public static final String MOD_ID = "nexus";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static ModuleRegistry modules;

    @Override
    public void onInitializeClient() {
        modules = new ModuleRegistry();
        modules.register(new HudModule());
        modules.register(new SprintModule());
        modules.register(new SpeedModule());
        modules.register(new FlightModule());
        modules.register(new LongJumpModule());
        modules.register(new AirJumpModule());
        modules.register(new DolphinModule());
        modules.register(new NoFallModule());
        modules.register(new HighJumpModule());
        AdminTools.initialize();
        ClickGui.initialize();

        LOGGER.info("NEXUS {} initialized ({} modules registered).",
                "0.4.0", modules.all().size());
    }

    public static ModuleRegistry modules() {
        if (modules == null) {
            throw new IllegalStateException("NEXUS has not initialized yet.");
        }
        return modules;
    }
}

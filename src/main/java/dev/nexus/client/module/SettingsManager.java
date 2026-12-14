package dev.nexus.client.module;

import dev.nexus.client.NexusClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Properties;

public final class SettingsManager {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nexus.properties");

    private SettingsManager() {}

    public static void load(ModuleRegistry registry) {
        if (!Files.exists(FILE)) return;

        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(FILE)) {
            properties.load(input);
        } catch (IOException exception) {
            NexusClient.LOGGER.error("Could not load NEXUS settings.", exception);
            return;
        }

        for (Module module : registry.all()) {
            String moduleKey = encode(module.name());
            String enabled = properties.getProperty("module." + moduleKey + ".enabled");
            if (enabled != null) {
                module.setEnabled(Boolean.parseBoolean(enabled));
            }

            for (Setting setting : module.settings()) {
                String key = "setting." + moduleKey + "." + encode(setting.name());
                String value = properties.getProperty(key);
                if (value == null) continue;

                try {
                    if (setting instanceof NumberSetting number) {
                        number.setValue(Double.parseDouble(value));
                    } else if (setting instanceof BooleanSetting toggle) {
                        toggle.setValue(Boolean.parseBoolean(value));
                    } else if (setting instanceof ModeSetting mode) {
                        mode.setValue(value);
                    }
                } catch (RuntimeException exception) {
                    NexusClient.LOGGER.warn("Ignoring invalid saved value for {} / {}.",
                            module.name(), setting.name(), exception);
                }
            }
        }
        NexusClient.LOGGER.info("Loaded NEXUS settings from {}.", FILE);
    }

    public static void save(ModuleRegistry registry) {
        Properties properties = new Properties();
        for (Module module : registry.all()) {
            String moduleKey = encode(module.name());
            properties.setProperty("module." + moduleKey + ".enabled",
                    Boolean.toString(module.isEnabled()));

            for (Setting setting : module.settings()) {
                String key = "setting." + moduleKey + "." + encode(setting.name());
                String value;
                if (setting instanceof NumberSetting number) {
                    value = Double.toString(number.value());
                } else if (setting instanceof BooleanSetting toggle) {
                    value = Boolean.toString(toggle.value());
                } else if (setting instanceof ModeSetting mode) {
                    value = mode.value();
                } else {
                    continue;
                }
                properties.setProperty(key, value);
            }
        }

        Path temporaryFile = null;
        try {
            Files.createDirectories(FILE.getParent());
            temporaryFile = Files.createTempFile(FILE.getParent(), "nexus-", ".tmp");
            try (OutputStream output = Files.newOutputStream(temporaryFile)) {
                properties.store(output, "NEXUS client settings");
            }

            try {
                Files.move(temporaryFile, FILE, StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException atomicMoveException) {
                Files.move(temporaryFile, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
            NexusClient.LOGGER.info("Saved NEXUS settings to {}.", FILE);
        } catch (IOException exception) {
            NexusClient.LOGGER.error("Could not save NEXUS settings.", exception);
            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException cleanupException) {
                    exception.addSuppressed(cleanupException);
                }
            }
        }
    }

    private static String encode(String value) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}

package dev.nexus.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public abstract class Module {
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final List<Setting> settings = new ArrayList<>();
    private boolean enabled;

    protected Module(String name, String description, ModuleCategory category) {
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
        this.category = Objects.requireNonNull(category);
    }

    public final String name() { return name; }
    public final String description() { return description; }
    public final ModuleCategory category() { return category; }
    public final boolean isEnabled() { return enabled; }
    public final List<Setting> settings() { return Collections.unmodifiableList(settings); }

    protected final NumberSetting addNumberSetting(String name, String description,
                                                    double defaultValue, double min,
                                                    double max, double step) {
        NumberSetting setting = new NumberSetting(name, description, defaultValue, min, max, step);
        settings.add(setting);
        return setting;
    }

    protected final BooleanSetting addBooleanSetting(String name, String description, boolean defaultValue) {
        BooleanSetting setting = new BooleanSetting(name, description, defaultValue);
        settings.add(setting);
        return setting;
    }

    protected final ModeSetting addModeSetting(String name, String description,
                                               List<String> modes, String defaultMode) {
        ModeSetting setting = new ModeSetting(name, description, modes, defaultMode);
        settings.add(setting);
        return setting;
    }

    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable();
        else onDisable();
    }

    public final void toggle() {
        setEnabled(!enabled);
    }

    protected void onEnable() {}
    protected void onDisable() {}
}

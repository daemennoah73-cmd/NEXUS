package dev.nexus.client.module;

import java.util.Objects;

public final class BooleanSetting implements Setting {
    private final String name;
    private final String description;
    private final boolean defaultValue;
    private boolean value;

    public BooleanSetting(String name, String description, boolean defaultValue) {
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
        this.defaultValue = defaultValue;
        this.value = defaultValue;
    }

    @Override public String name() { return name; }
    @Override public String description() { return description; }
    public boolean value() { return value; }
    public void toggle() { value = !value; }
    public void setValue(boolean value) { this.value = value; }
    @Override public void reset() { value = defaultValue; }
}

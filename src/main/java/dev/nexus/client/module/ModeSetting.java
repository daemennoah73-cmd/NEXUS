package dev.nexus.client.module;

import java.util.List;
import java.util.Objects;

public final class ModeSetting implements Setting {
    private final String name;
    private final String description;
    private final List<String> modes;
    private final String defaultMode;
    private int index;

    public ModeSetting(String name, String description, List<String> modes, String defaultMode) {
        this.name = Objects.requireNonNull(name);
        this.description = Objects.requireNonNull(description);
        this.modes = List.copyOf(modes);
        this.defaultMode = Objects.requireNonNull(defaultMode);
        if (this.modes.isEmpty()) throw new IllegalArgumentException("A mode setting needs at least one mode");
        int selected = this.modes.indexOf(defaultMode);
        if (selected < 0) throw new IllegalArgumentException("Default mode is not in the mode list");
        this.index = selected;
    }

    @Override public String name() { return name; }
    @Override public String description() { return description; }
    public String value() { return modes.get(index); }
    public List<String> modes() { return modes; }

    public void next() { index = (index + 1) % modes.size(); }
    public void previous() { index = (index - 1 + modes.size()) % modes.size(); }
    @Override public void reset() { setValue(defaultMode); }
    public void setValue(String value) {
        int selected = modes.indexOf(value);
        if (selected >= 0) index = selected;
    }
}

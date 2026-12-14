package dev.nexus.client.module;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class ModuleRegistry {
    private final Map<String, Module> modules = new LinkedHashMap<>();

    public void register(Module module) {
        String key = normalize(module.name());
        if (modules.putIfAbsent(key, module) != null) {
            throw new IllegalArgumentException("Duplicate module: " + module.name());
        }
    }

    public Optional<Module> find(String name) {
        return Optional.ofNullable(modules.get(normalize(name)));
    }

    public Collection<Module> all() {
        return Collections.unmodifiableCollection(modules.values());
    }

    public Collection<Module> inCategory(ModuleCategory category) {
        return modules.values().stream()
                .filter(module -> module.category() == category)
                .toList();
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }
}

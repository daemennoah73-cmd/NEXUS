package dev.nexus.client.module;

public interface Setting {
    String name();
    String description();
    void reset();
}

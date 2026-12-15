package dev.nexus.client.gui;

import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class NexusTheme {
    private record Palette(String name, int accent, int secondary, int tertiary, int glow) {}

    private static final Palette[] PALETTES = {
            new Palette("NEON PURPLE", 0xFFB45CFF, 0xFF7B35D6, 0xFFE0B5FF, 0x66B45CFF),
            new Palette("VIOLET", 0xFF9B72FF, 0xFF6842D8, 0xFFD8C5FF, 0x669B72FF),
            new Palette("MAGENTA", 0xFFFF5EDB, 0xFFD13AB7, 0xFFFFB8EF, 0x66FF5EDB),
            new Palette("CYBER", 0xFF53F5E3, 0xFF9B72FF, 0xFFFF65D8, 0x6653F5E3),
            new Palette("MINT", 0xFF87DFD0, 0xFF4EAFA0, 0xFFB8F4E4, 0x6687DFD0),
            new Palette("OCEAN", 0xFF63B8FF, 0xFF397FC4, 0xFFA8DCFF, 0x6663B8FF),
            new Palette("ROSE", 0xFFFF91B5, 0xFFD85F8A, 0xFFFFC1D5, 0x66FF91B5),
            new Palette("AMBER", 0xFFFFC078, 0xFFD98B42, 0xFFFFE0A8, 0x66FFC078),
            new Palette("CRIMSON", 0xFFFF7777, 0xFFD84C5C, 0xFFFFB0B0, 0x66FF7777),
            new Palette("ARCTIC", 0xFF9CEBFF, 0xFF55BBD6, 0xFFD2F7FF, 0x669CEBFF),
            new Palette("LIME", 0xFFB9E879, 0xFF82B84B, 0xFFDDF7AD, 0x66B9E879),
            new Palette("SUNSET", 0xFFFF9B71, 0xFFE45D83, 0xFFFFD18B, 0x66FF9B71)
    };

    private static int selected;
    private static boolean loaded;

    private NexusTheme() {}

    private static void load() {
        if (loaded) return;
        loaded = true;
        try {
            Path file = configPath();
            if (Files.exists(file)) {
                int stored = Integer.parseInt(Files.readString(file).trim());
                if (stored >= 0 && stored < PALETTES.length) selected = stored;
            }
        } catch (Exception ignored) {
            selected = 0;
        }
    }

    private static Path configPath() {
        return Minecraft.getInstance().gameDirectory.toPath()
                .resolve("config").resolve("nexus-theme.txt");
    }

    public static String name() { load(); return PALETTES[selected].name(); }
    public static String name(int index) { return index >= 0 && index < PALETTES.length ? PALETTES[index].name() : name(); }
    public static int color(int index, int variant) {
        if (index < 0 || index >= PALETTES.length) return accent();
        Palette palette = PALETTES[index];
        return switch (Math.floorMod(variant, 3)) {
            case 0 -> palette.accent();
            case 1 -> palette.secondary();
            default -> palette.tertiary();
        };
    }
    public static int accent() { load(); return PALETTES[selected].accent(); }
    public static int secondary() { load(); return PALETTES[selected].secondary(); }
    public static int glow() { load(); return PALETTES[selected].glow(); }
    public static int tertiary() { load(); return PALETTES[selected].tertiary(); }
    public static int count() { return PALETTES.length; }
    public static int selectedIndex() { load(); return selected; }
    public static int color(int variant) {
        load();
        return switch (Math.floorMod(variant, 3)) {
            case 0 -> PALETTES[selected].accent();
            case 1 -> PALETTES[selected].secondary();
            default -> PALETTES[selected].tertiary();
        };
    }
    public static void select(int index) {
        load();
        if (index >= 0 && index < PALETTES.length && selected != index) {
            selected = index;
            save();
        }
    }

    public static void next() {
        load();
        selected = (selected + 1) % PALETTES.length;
        save();
    }

    private static void save() {
        try {
            Path file = configPath();
            Files.createDirectories(file.getParent());
            Files.writeString(file, Integer.toString(selected));
        } catch (IOException ignored) {
            // The selected palette remains active for this session if disk access fails.
        }
    }
}

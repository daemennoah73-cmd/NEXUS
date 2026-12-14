package dev.nexus.client.admin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AdminToolsScreen extends Screen {
    private static final int PANEL_WIDTH = 360;
    private static final int BUTTON_HEIGHT = 20;
    private static final int GAP = 6;

    private EditBox commandField;

    public AdminToolsScreen() {
        super(Component.literal("NEXUS // ADMIN TOOLS"));
    }

    @Override
    protected void init() {
        int left = (this.width - PANEL_WIDTH) / 2;
        int buttonWidth = (PANEL_WIDTH - GAP) / 2;
        int top = Math.max(34, (this.height - 230) / 2);

        addCommandButton(left, top, buttonWidth, "Creative", "gamemode creative @s");
        addCommandButton(left + buttonWidth + GAP, top, buttonWidth, "Survival", "gamemode survival @s");
        addCommandButton(left, top + 26, buttonWidth, "Adventure", "gamemode adventure @s");
        addCommandButton(left + buttonWidth + GAP, top + 26, buttonWidth, "Spectator", "gamemode spectator @s");
        addCommandButton(left, top + 52, buttonWidth, "Set Day", "time set day");
        addCommandButton(left + buttonWidth + GAP, top + 52, buttonWidth, "Set Night", "time set night");
        addCommandButton(left, top + 78, buttonWidth, "Clear Weather", "weather clear");
        addCommandButton(left + buttonWidth + GAP, top + 78, buttonWidth, "Rain", "weather rain");
        addCommandButton(left, top + 104, buttonWidth, "Heal", "effect give @s minecraft:instant_health 1 1 true");
        addCommandButton(left + buttonWidth + GAP, top + 104, buttonWidth, "Feed", "effect give @s minecraft:saturation 1 5 true");
        addCommandButton(left, top + 130, buttonWidth, "Clear Effects", "effect clear @s");
        addCommandButton(left + buttonWidth + GAP, top + 130, buttonWidth, "Set Spawn", "spawnpoint @s");
        addCommandButton(left, top + 156, buttonWidth, "Set World Spawn", "setworldspawn");
        addCommandButton(left + buttonWidth + GAP, top + 156, buttonWidth, "Save World", "save-all");

        int fieldY = top + 188;
        this.commandField = new EditBox(this.font, left, fieldY,
                PANEL_WIDTH - 92, BUTTON_HEIGHT,
                Component.literal("Enter a server command"));
        this.commandField.setMaxLength(256);
        this.commandField.setValue("time set day");
        this.addRenderableWidget(this.commandField);

        this.addRenderableWidget(
                Button.builder(Component.literal("RUN"), button ->
                                runCommand(this.commandField.getValue()))
                        .bounds(left + PANEL_WIDTH - 84, fieldY, 84, BUTTON_HEIGHT)
                        .build()
        );
    }

    private void addCommandButton(int x, int y, int width, String label, String command) {
        this.addRenderableWidget(
                Button.builder(Component.literal(label), button -> runCommand(command))
                        .bounds(x, y, width, BUTTON_HEIGHT)
                        .build()
        );
    }

    private static void runCommand(String rawCommand) {
        String command = rawCommand == null ? "" : rawCommand.trim();
        if (command.startsWith("/")) command = command.substring(1).trim();
        if (command.isEmpty() || command.length() > 256) return;

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.getConnection() == null) return;
        client.getConnection().sendCommand(command);
    }
}

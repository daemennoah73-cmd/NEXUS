package dev.nexus.client.admin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class AdminToolsScreen extends Screen {
    private static final int PANEL_WIDTH = 520;
    private static final int PANEL_HEIGHT = 472;
    private static final int GAP = 8;
    private static final int BUTTON_HEIGHT = 38;

    private int panelLeft;
    private int panelTop;
    private EditBox commandField;
    private String feedback = "READY  /  COMMANDS ARE SENT TO THE CURRENT SERVER";
    private int feedbackColor = 0xFF91A5A6;

    public AdminToolsScreen() {
        super(Component.literal("NEXUS // ADMIN TOOLS"));
    }

    @Override
    protected void init() {
        clearWidgets();

        int panelWidth = Math.min(PANEL_WIDTH, Math.max(240, this.width - 24));
        int panelHeight = Math.min(PANEL_HEIGHT, Math.max(300, this.height - 24));
        panelLeft = (this.width - panelWidth) / 2;
        panelTop = (this.height - panelHeight) / 2;

        addRenderableWidget(new AdminPanelBackground(this));

        int innerLeft = panelLeft + 18;
        int innerWidth = panelWidth - 36;
        int columnGap = 9;
        int columnWidth = (innerWidth - columnGap) / 2;
        int startY = panelTop + 92;
        int rowStep = BUTTON_HEIGHT + GAP;

        String[][] commands = {
                {"CREATIVE", "gamemode creative @s", "SURVIVAL", "gamemode survival @s"},
                {"ADVENTURE", "gamemode adventure @s", "SPECTATOR", "gamemode spectator @s"},
                {"SET DAY", "time set day", "SET NIGHT", "time set night"},
                {"CLEAR WEATHER", "weather clear", "START RAIN", "weather rain"},
                {"HEAL", "effect give @s minecraft:instant_health 1 1 true",
                        "FEED", "effect give @s minecraft:saturation 1 5 true"},
                {"CLEAR EFFECTS", "effect clear @s", "SET SPAWN", "spawnpoint @s"},
                {"WORLD SPAWN", "setworldspawn", "SAVE WORLD", "save-all"}
        };

        for (int row = 0; row < commands.length; row++) {
            int y = startY + row * rowStep;
            addAction(innerLeft, y, columnWidth, commands[row][0], commands[row][1],
                    0xFF87DFD0, row * 2);
            addAction(innerLeft + columnWidth + columnGap, y, columnWidth,
                    commands[row][2], commands[row][3], 0xFF6FAFA5, row * 2 + 1);
        }

        int commandY = startY + commands.length * rowStep + 5;
        int runWidth = 82;
        int fieldWidth = innerWidth - runWidth - 8;
        commandField = new EditBox(this.font, innerLeft, commandY, fieldWidth, 25,
                Component.literal("Enter a server command"));
        commandField.setMaxLength(256);
        commandField.setValue("time set day");
        commandField.setBordered(false);
        commandField.setTextColor(0xFFEAF4F1);
        commandField.setHint(Component.literal("type a command..."));
        addRenderableWidget(commandField);

        addRenderableWidget(new AdminActionButton(
                innerLeft + fieldWidth + 8, commandY - 1, runWidth, 27,
                "RUN COMMAND", "Send the command field to the server",
                () -> runCommand(commandField.getValue()), 0xFF87DFD0, 14
        ));
    }

    private void addAction(int x, int y, int width, String label, String command,
                           int accent, int order) {
        addRenderableWidget(new AdminActionButton(x, y, width, BUTTON_HEIGHT,
                label, command, () -> runCommand(command), accent, order));
    }

    private void runCommand(String rawCommand) {
        String command = rawCommand == null ? "" : rawCommand.trim();
        if (command.startsWith("/")) command = command.substring(1).trim();
        if (command.isEmpty() || command.length() > 256) {
            feedback = "ENTER A COMMAND (1–256 CHARACTERS)";
            feedbackColor = 0xFFFFB978;
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.getConnection() == null) {
            feedback = "NO ACTIVE SERVER CONNECTION";
            feedbackColor = 0xFFFF8B8B;
            return;
        }

        client.getConnection().sendCommand(command);
        feedback = "COMMAND SENT  /  " + command;
        feedbackColor = 0xFF87DFD0;
    }

    private void drawPanel(GuiGraphicsExtractor graphics, float open, float ambient) {
        graphics.fill(0, 0, width, height, 0xB8070D11);

        int lift = Math.round((1.0F - open) * 13.0F);
        int left = panelLeft;
        int top = panelTop + lift;
        int right = left + Math.min(PANEL_WIDTH, Math.max(240, width - 24));
        int bottom = top + Math.min(PANEL_HEIGHT, Math.max(300, height - 24));

        graphics.fill(left - 1, top - 1, right + 1, bottom + 1, 0x503B756D);
        graphics.fill(left, top, right, bottom, 0xF20D151B);
        graphics.fill(left + 1, top + 1, right - 1, top + 78, 0xF218292D);
        graphics.outline(left, top, right - left, bottom - top, 0xFF38534F);

        // A restrained animated accent sweep gives the header life without flashing.
        int sweepWidth = 76;
        int sweepX = left + 18 + Math.round((right - left - 36 - sweepWidth) * ambient);
        graphics.fill(sweepX, top + 76, sweepX + sweepWidth, top + 78, 0x6687DFD0);
        graphics.fill(left + 18, top + 78, right - 18, top + 79, 0xFF30443F);

        var font = Minecraft.getInstance().font;
        int alpha = Math.round(255.0F * open);
        graphics.text(font, "NEXUS", left + 19, top + 17, (alpha << 24) | 0x00EAF5F1, true);
        graphics.text(font, "// ADMIN CONTROL", left + 83, top + 18,
                (alpha << 24) | 0x0087DFD0, true);
        graphics.text(font, "SERVER UTILITIES", left + 19, top + 38,
                (alpha << 24) | 0x009BAEAA, false);
        graphics.text(font, "LIVE SESSION", right - 103, top + 19,
                (alpha << 24) | 0x0087DFD0, true);
        graphics.fill(right - 103, top + 39, right - 94, top + 48, 0xFF87DFD0);
        graphics.text(font, "CONNECTED", right - 88, top + 39,
                (alpha << 24) | 0x00B9C9C4, false);

        int feedbackY = bottom - 17;
        graphics.text(font, feedback, left + 19, feedbackY,
                (alpha << 24) | (feedbackColor & 0x00FFFFFF), false);
        graphics.text(font, "ESC  /  CLOSE", right - 91, feedbackY,
                (alpha << 24) | 0x007C918D, false);
    }

    private static float easeOutCubic(float value) {
        float inverse = 1.0F - Math.max(0.0F, Math.min(1.0F, value));
        return 1.0F - inverse * inverse * inverse;
    }

    private static int blend(int from, int to, float amount) {
        float t = Math.max(0.0F, Math.min(1.0F, amount));
        int a = Math.round(((from >>> 24) & 255) + ((((to >>> 24) & 255) - ((from >>> 24) & 255)) * t));
        int r = Math.round(((from >>> 16) & 255) + ((((to >>> 16) & 255) - ((from >>> 16) & 255)) * t));
        int g = Math.round(((from >>> 8) & 255) + ((((to >>> 8) & 255) - ((from >>> 8) & 255)) * t));
        int b = Math.round((from & 255) + (((to & 255) - (from & 255)) * t));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int fade(int color, float progress) {
        int alpha = Math.round(((color >>> 24) & 255) * Math.max(0.0F, Math.min(1.0F, progress)));
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private static final class AdminPanelBackground extends AbstractWidget {
        private final AdminToolsScreen owner;
        private float openProgress;
        private float ambient;

        private AdminPanelBackground(AdminToolsScreen owner) {
            super(0, 0, owner.width, owner.height, Component.empty());
            this.owner = owner;
            this.active = false;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            openProgress = Math.min(1.0F, openProgress + 0.075F);
            ambient += 0.0035F;
            if (ambient > 1.0F) ambient = 0.0F;
            owner.drawPanel(graphics, easeOutCubic(openProgress), ambient);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput builder) {}
    }

    private static final class AdminActionButton extends AbstractWidget {
        private final String label;
        private final String detail;
        private final Runnable action;
        private final int accent;
        private final int order;
        private float hover;
        private float reveal;

        private AdminActionButton(int x, int y, int width, int height, String label,
                                  String detail, Runnable action, int accent, int order) {
            super(x, y, width, height, Component.literal(label));
            this.label = label;
            this.detail = detail;
            this.action = action;
            this.accent = accent;
            this.order = order;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            float target = isHovered() ? 1.0F : 0.0F;
            hover += (target - hover) * 0.22F;
            float delay = Math.min(0.28F, order * 0.018F);
            reveal = Math.min(1.0F, reveal + 0.12F);
            float visible = easeOutCubic(Math.max(0.0F, (reveal - delay) / (1.0F - delay)));

            int background = blend(0xD0142026, 0xF0213737, hover);
            graphics.fill(getX(), getY(), getX() + width, getY() + height,
                    fade(background, visible));
            graphics.fill(getX(), getY(), getX() + 3, getY() + height,
                    fade(blend(0xFF34464A, accent, hover), visible));
            graphics.outline(getX(), getY(), width, height,
                    fade(blend(0x80384B4E, 0xCC87DFD0, hover), visible));

            var font = Minecraft.getInstance().font;
            int textY = getY() + (height - font.lineHeight) / 2;
            int labelColor = fade(blend(0xFFE0EAE7, 0xFFFFFFFF, hover), visible);
            graphics.text(font, label, getX() + 11, textY, labelColor, true);

            if (width > 175 && detail != null && !detail.isEmpty()) {
                String hint = detail.length() > 24 ? detail.substring(0, 21) + "..." : detail;
                int hintWidth = font.width(hint);
                int available = width - font.width(label) - 30;
                if (hintWidth > available && available > 18) {
                    while (hint.length() > 3 && font.width(hint) > available) {
                        hint = hint.substring(0, hint.length() - 4) + "...";
                    }
                    hintWidth = font.width(hint);
                }
                if (available > 18 && hintWidth <= available) {
                    graphics.text(font, hint, getX() + width - hintWidth - 10,
                            textY, fade(0xFF829995, visible), false);
                }
            }

            if (hover > 0.02F) {
                graphics.fill(getX() + width - 4, getY() + 7,
                        getX() + width - 3, getY() + height - 7,
                        fade(accent, hover * visible));
            }
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            action.run();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput builder) {}
    }
}

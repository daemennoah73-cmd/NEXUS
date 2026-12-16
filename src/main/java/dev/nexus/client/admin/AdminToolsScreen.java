package dev.nexus.client.admin;

import dev.nexus.client.gui.NexusTheme;
import dev.nexus.client.gui.ClickGui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class AdminToolsScreen extends Screen {
    private static final int PANEL_MAX_WIDTH = 900;
    private static final int PANEL_MAX_HEIGHT = 620;
    private static final int ROW_HEIGHT = 58;
    private static final int ROW_GAP = 10;
    private static final int HEADER_HEIGHT = 84;
    private static final int FOOTER_HEIGHT = 82;

    private static final String[][] COMMANDS = {
            {"CREATIVE", "gamemode creative @s", "SURVIVAL", "gamemode survival @s"},
            {"ADVENTURE", "gamemode adventure @s", "SPECTATOR", "gamemode spectator @s"},
            {"SET DAY", "time set day", "SET NIGHT", "time set night"},
            {"CLEAR WEATHER", "weather clear", "START RAIN", "weather rain"},
            {"HEAL", "effect give @s minecraft:instant_health 1 1 true",
                    "FEED", "effect give @s minecraft:saturation 1 5 true"},
            {"CLEAR EFFECTS", "effect clear @s", "SET SPAWN", "spawnpoint @s"},
            {"WORLD SPAWN", "setworldspawn", "SAVE WORLD", "save-all"}
    };

    private final Screen parent;
    private int panelLeft, panelTop, panelWidth, panelHeight;
    private int scrollOffset, visibleRows;
    private int elapsedTicks;
    private int feedbackTicks;
    private EditBox commandField;
    private String commandDraft = "time set day";
    private String selectedCommand = "time set day";
    private String selectedLabel = "SET DAY";
    private String feedback = "READY  /  COMMANDS ARE SENT TO THE CURRENT SERVER";
    private int feedbackColor = 0xFFB3A1C7;

    public AdminToolsScreen(Screen parent) {
        super(Component.literal("NEXUS // SERVER UTILITIES"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearWidgets();
        panelWidth = Math.min(PANEL_MAX_WIDTH, Math.max(260, width - 28));
        panelHeight = Math.min(PANEL_MAX_HEIGHT, Math.max(320, height - 24));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        addRenderableWidget(new AdminPanelBackground(this));

        int innerLeft = panelLeft + 22;
        int innerWidth = panelWidth - 44;
        int contentTop = panelTop + HEADER_HEIGHT + 17;
        int footerTop = panelTop + panelHeight - FOOTER_HEIGHT;
        int availableHeight = Math.max(ROW_HEIGHT, footerTop - contentTop - 14);
        visibleRows = Math.max(1, Math.min(COMMANDS.length,
                (availableHeight + ROW_GAP) / (ROW_HEIGHT + ROW_GAP)));
        scrollOffset = Math.max(0, Math.min(scrollOffset, COMMANDS.length - visibleRows));

        int gap = Math.min(14, Math.max(8, innerWidth / 45));
        int columnWidth = (innerWidth - gap) / 2;
        for (int visible = 0; visible < visibleRows; visible++) {
            int row = scrollOffset + visible;
            int y = contentTop + visible * (ROW_HEIGHT + ROW_GAP);
            addAction(innerLeft, y, columnWidth, COMMANDS[row][0], COMMANDS[row][1],
                    NexusTheme.accent(), row * 2);
            addAction(innerLeft + columnWidth + gap, y, columnWidth,
                    COMMANDS[row][2], COMMANDS[row][3], NexusTheme.secondary(), row * 2 + 1);
        }

        int inputY = footerTop + 9;
        int runWidth = Math.min(118, Math.max(82, innerWidth / 5));
        int fieldWidth = innerWidth - runWidth - 10;
        commandField = new EditBox(font, innerLeft, inputY, fieldWidth, 28,
                Component.literal("Enter a server command"));
        commandField.setMaxLength(256);
        commandField.setValue(commandDraft);
        commandField.setBordered(false);
        commandField.setTextColor(0xFFEAF4F1);
        commandField.setHint(Component.literal("type a command..."));
        addRenderableWidget(commandField);
        addRenderableWidget(new AdminActionButton(
                innerLeft + fieldWidth + 10, inputY, runWidth, 28,
                "USE COMMAND", "Run the selected command", () -> runCommand(commandField.getValue()),
                NexusTheme.accent(), 20, () -> false, this));
        addRenderableWidget(new AdminActionButton(
                innerLeft + innerWidth - 104, footerTop + 43, 104, 24,
                "BACK TO NEXUS", "Return to the module dashboard", this::closeScreen,
                0xFFFF8B8B, 21, () -> false, this));
    }

    private void addAction(int x, int y, int width, String label, String command,
                           int accent, int order) {
        addRenderableWidget(new AdminActionButton(x, y, width, ROW_HEIGHT,
                label, command, () -> selectCommand(label, command), accent, order,
                () -> command.equals(selectedCommand), this));
    }

    private void selectCommand(String label, String command) {
        selectedLabel = label;
        selectedCommand = command;
        commandDraft = command;
        if (commandField != null) commandField.setValue(command);
        setFeedback("SELECTED  /  " + label + "  —  PRESS USE COMMAND", NexusTheme.accent());
    }

    private void closeScreen() {
        if (commandField != null) commandDraft = commandField.getValue();
        Minecraft.getInstance().setScreenAndShow(parent);
    }

    private void runCommand(String rawCommand) {
        String command = rawCommand == null ? "" : rawCommand.trim();
        if (command.startsWith("/")) command = command.substring(1).trim();
        if (command.isEmpty() || command.length() > 256) {
            setFeedback("ENTER A COMMAND (1–256 CHARACTERS)", 0xFFFFB978);
            return;
        }
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.getConnection() == null) {
            setFeedback("NO ACTIVE SERVER CONNECTION", 0xFFFF8B8B);
            return;
        }
        client.getConnection().sendCommand(command);
        commandDraft = commandField == null ? "" : commandField.getValue();
        setFeedback("COMMAND SENT  /  " + command, NexusTheme.accent());
    }

    private void setFeedback(String message, int color) {
        feedback = message;
        feedbackColor = color;
        feedbackTicks = 0;
    }

    @Override
    public void tick() {
        super.tick();
        elapsedTicks++;
        feedbackTicks++;
        for (var child : children()) {
            if (child instanceof AdminActionButton button) {
                button.animate(elapsedTicks);
            }
        }
        if (commandField != null) commandDraft = commandField.getValue();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY,
                                 double horizontalAmount, double verticalAmount) {
        int contentTop = panelTop + HEADER_HEIGHT + 17;
        int footerTop = panelTop + panelHeight - FOOTER_HEIGHT;
        if (mouseX >= panelLeft && mouseX <= panelLeft + panelWidth
                && mouseY >= contentTop && mouseY < footerTop
                && COMMANDS.length > visibleRows) {
            int next = Math.max(0, Math.min(COMMANDS.length - visibleRows,
                    scrollOffset - (int) Math.signum(verticalAmount)));
            if (next != scrollOffset) {
                if (commandField != null) commandDraft = commandField.getValue();
                scrollOffset = next;
                rebuildWidgets();
            }
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void onClose() {
        if (commandField != null) commandDraft = commandField.getValue();
        if (parent == null) ClickGui.markExternalScreenClosed();
        super.onClose();
    }

    private void drawPanel(GuiGraphicsExtractor graphics) {
        float open = easeOutCubic(Math.min(1.0F, elapsedTicks / 15.0F));
        float ambient = elapsedTicks * 0.035F;
        int lift = Math.round((1.0F - open) * 18.0F);
        int left = panelLeft, top = panelTop + lift;
        int right = left + panelWidth, bottom = top + panelHeight;

        graphics.fill(0, 0, width, height, 0xD6070D11);
        graphics.fill(left - 2, top - 2, right + 2, bottom + 2, fade(0x504C2674, open));
        graphics.fill(left, top, right, bottom, fade(0xF2100D1A, open));
        graphics.fillGradient(left + 1, top + 1, right - 1, top + HEADER_HEIGHT,
                fade(0xFF241A35, open), fade(0xFF171020, open));
        graphics.outline(left, top, panelWidth, panelHeight, fade(NexusTheme.secondary(), open));

        int sweepWidth = Math.max(42, panelWidth / 5);
        int sweepTravel = Math.max(1, panelWidth - 44 - sweepWidth);
        int sweepX = left + 22 + Math.round((float) ((Math.sin(ambient) + 1.0) * 0.5) * sweepTravel);
        graphics.fill(sweepX, top + HEADER_HEIGHT - 2, sweepX + sweepWidth,
                top + HEADER_HEIGHT, fade(NexusTheme.accent(), open * 0.48F));
        graphics.fill(left + 22, top + HEADER_HEIGHT, right - 22,
                top + HEADER_HEIGHT + 1, fade(NexusTheme.secondary(), open));

        int a = Math.round(255 * open);
        graphics.text(font, "NEXUS", left + 22, top + 17, (a << 24) | 0x00EAF5F1, true);
        graphics.text(font, "// SERVER UTILITIES", left + 108, top + 18,
                (a << 24) | (NexusTheme.accent() & 0x00FFFFFF), true);
        graphics.text(font, "PLAYER ACTIONS  /  WORLD TOOLS  /  COMMAND CONSOLE", left + 22, top + 41,
                (a << 24) | 0x009BAEAA, false);

        String session = Minecraft.getInstance().getConnection() == null ? "OFFLINE" : "CONNECTED";
        int sessionWidth = font.width(session);
        int sessionX = right - sessionWidth - 43;
        graphics.text(font, "LIVE SESSION", sessionX, top + 18,
                (a << 24) | 0x0087DFD0, true);
        int statusColor = session.equals("CONNECTED") ? NexusTheme.accent() : 0xFFFF8B8B;
        graphics.fill(sessionX, top + 42, sessionX + 9, top + 51, fade(statusColor, open));
        graphics.text(font, session, sessionX + 16, top + 40,
                (a << 24) | (session.equals("CONNECTED") ? 0x00B9C9C4 : 0x00FFAAAA), false);

        int footerTop = top + panelHeight - FOOTER_HEIGHT;
        graphics.fill(left + 1, footerTop, right - 1, bottom - 1, fade(0xFF100D19, open));
        graphics.fill(left + 22, footerTop, right - 22, footerTop + 1, fade(NexusTheme.secondary(), open));
        graphics.text(font, feedback, left + 22, bottom - 19,
                fade(feedbackColor, open * (feedbackTicks < 8 ? 0.78F + feedbackTicks * 0.027F : 1.0F)), false);
        graphics.text(font, "SELECTED  /  " + selectedLabel, left + 22, footerTop + 17,
                fade(NexusTheme.accent(), open), true);
        graphics.text(font, "BACK TO NEXUS", right - font.width("BACK TO NEXUS") - 22,
                bottom - 19, fade(0xFF7C918D, open), false);

        if (COMMANDS.length > visibleRows) {
            String page = (scrollOffset + 1) + "–" + (scrollOffset + visibleRows)
                    + " / " + COMMANDS.length;
            graphics.text(font, page, right - font.width(page) - 22,
                    top + HEADER_HEIGHT + 5, fade(0xFF9F82B8, open), false);
        }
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
        private AdminPanelBackground(AdminToolsScreen owner) {
            super(0, 0, owner.width, owner.height, Component.empty());
            this.owner = owner;
            this.active = false;
        }
        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            owner.drawPanel(graphics);
        }
        @Override
        protected void updateWidgetNarration(NarrationElementOutput builder) {}
    }

    private static final class AdminActionButton extends AbstractWidget {
        private final String label, detail;
        private final Runnable action;
        private final int accent, order;
        private final java.util.function.BooleanSupplier selected;
        private final AdminToolsScreen owner;
        private float hover, reveal, selectedProgress;

        private AdminActionButton(int x, int y, int width, int height, String label,
                                  String detail, Runnable action, int accent, int order,
                                  java.util.function.BooleanSupplier selected, AdminToolsScreen owner) {
            super(x, y, width, height, Component.literal(label));
            this.label = label;
            this.detail = detail;
            this.action = action;
            this.accent = accent;
            this.order = order;
            this.selected = selected;
            this.owner = owner;
        }

        private void animate(int tick) {
            float targetHover = isHovered() ? 1.0F : 0.0F;
            hover += (targetHover - hover) * 0.28F;
            float targetReveal = Math.max(0.0F, Math.min(1.0F,
                    (tick - 2.0F - order * 1.15F) / 9.0F));
            reveal += (targetReveal - reveal) * 0.42F;
            float targetSelected = selected.getAsBoolean() ? 1.0F : 0.0F;
            selectedProgress += (targetSelected - selectedProgress) * 0.24F;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            float slide = (1.0F - reveal) * 9.0F;
            int x = getX();
            int y = getY() + Math.round(slide);
            int background = blend(0xD0142026, 0xF0213737, hover);
            graphics.fill(x, y, x + width, y + height, fade(background, reveal));
            graphics.fill(x, y, x + 3, y + height,
                    fade(blend(0xFF3A2A50, accent, hover), reveal));
            var font = Minecraft.getInstance().font;
            boolean isSelected = selected.getAsBoolean();
            float selectedGlow = selectedProgress;
            graphics.outline(x, y, width, height,
                    fade(blend(0x80384B4E, (0xFF000000 | (NexusTheme.accent() & 0x00FFFFFF)),
                            Math.max(hover, selectedGlow * 0.9F)), reveal));
            if (isSelected) {
                graphics.fill(x + 4, y + height - 3, x + width - 4, y + height - 2,
                        fade(NexusTheme.accent(), reveal * selectedGlow * 0.9F));
                graphics.text(font, "SELECTED", x + width - font.width("SELECTED") - 12,
                        y + 11, fade(NexusTheme.accent(), reveal * selectedGlow), true);
            }

            graphics.text(font, label, x + 14, y + 11,
                    fade(blend(0xFFE0EAE7, 0xFFFFFFFF, hover), reveal), true);

            if (detail != null && !detail.isEmpty()) {
                String hint = detail;
                int available = width - 24;
                while (hint.length() > 3 && font.width(hint) > available) {
                    hint = hint.substring(0, hint.length() - 4) + "...";
                }
                graphics.text(font, hint, x + 14, y + 36,
                        fade(0xFF9F8CB8, reveal), false);
            }
            if (hover > 0.02F) {
                int barHeight = Math.round((height - 12) * hover);
                graphics.fill(x + width - 4, y + (height - barHeight) / 2,
                        x + width - 3, y + (height + barHeight) / 2,
                        fade(accent, hover * reveal));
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

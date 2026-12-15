package dev.nexus.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ThemePickerScreen extends Screen {
    private final Screen parent;
    private int panelLeft, panelTop, panelWidth, panelHeight;
    private int ticks;
    private float ambient;

    public ThemePickerScreen(Screen parent) {
        super(Component.literal("NEXUS // THEME STUDIO"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearWidgets();
        panelWidth = Math.min(650, Math.max(260, width - 28));
        panelHeight = Math.min(430, Math.max(260, height - 24));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;
        addRenderableWidget(new ThemeBackground(this));

        int columns = panelWidth < 390 ? 2 : 4;
        int gap = 10;
        int innerWidth = panelWidth - 40;
        int cardWidth = (innerWidth - (columns - 1) * gap) / columns;
        int cardHeight = 68;
        int rows = (NexusTheme.count() + columns - 1) / columns;
        int totalHeight = rows * cardHeight + (rows - 1) * gap;
        int startY = panelTop + 88 + Math.max(0, (panelHeight - 160 - totalHeight) / 2);
        for (int i = 0; i < NexusTheme.count(); i++) {
            int column = i % columns;
            int row = i / columns;
            int x = panelLeft + 20 + column * (cardWidth + gap);
            int y = startY + row * (cardHeight + gap);
            addRenderableWidget(new PaletteCard(x, y, cardWidth, cardHeight, i));
        }

        addRenderableWidget(new ThemeBackButton(panelLeft + panelWidth - 116,
                panelTop + panelHeight - 42, 96, 26, this));
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        ambient += 0.035F;
        for (var child : children()) {
            if (child instanceof PaletteCard card) card.animate();
            if (child instanceof ThemeBackButton button) button.animate();
        }
    }

    private void drawPanel(GuiGraphicsExtractor graphics) {
        float open = Math.min(1.0F, ticks / 12.0F);
        float eased = 1.0F - (float) Math.pow(1.0F - open, 3.0F);
        int lift = Math.round((1.0F - eased) * 12.0F);
        int left = panelLeft;
        int top = panelTop + lift;
        int right = left + panelWidth;
        int bottom = top + panelHeight;

        graphics.fill(0, 0, width, height, 0xD9081015);
        graphics.fill(left - 2, top - 2, right + 2, bottom + 2, fade(NexusTheme.glow(), eased));
        graphics.fill(left, top, right, bottom, fade(0xF2141E26, eased));
        graphics.outline(left, top, panelWidth, panelHeight, fade(0xFF344A4D, eased));
        graphics.fillGradient(left + 1, top + 1, right - 1, top + 66,
                fade(0xFF1E3336, eased), fade(0xFF111B22, eased));
        graphics.fill(left + 20, top + 16, left + 24, top + 42,
                fade(NexusTheme.accent(), eased));

        int sweepWidth = Math.max(40, panelWidth / 6);
        int travel = Math.max(1, panelWidth - 44 - sweepWidth);
        int sweepX = left + 22 + Math.round((float) ((Math.sin(ambient) + 1.0) * 0.5) * travel);
        graphics.fill(sweepX, top + 63, sweepX + sweepWidth, top + 65,
                fade(NexusTheme.accent(), eased * 0.72F));

        graphics.text(font, "NEXUS  /  THEME STUDIO", left + 34, top + 17,
                fade(0xFFEAF4F1, eased), true);
        graphics.text(font, "Choose a palette. Your interface updates instantly and remembers it.",
                left + 20, top + 49, fade(0xFF91A5A6, eased), false);

        String selected = "ACTIVE  /  " + NexusTheme.name();
        graphics.text(font, selected, left + 20, bottom - 27,
                fade(NexusTheme.accent(), eased), true);
        graphics.text(font, "12 CURATED PALETTES",
                right - font.width("12 CURATED PALETTES") - 20, bottom - 27,
                fade(0xFF7F9692, eased), true);
    }

    private static int fade(int color, float progress) {
        int alpha = Math.round(((color >>> 24) & 255)
                * Math.max(0.0F, Math.min(1.0F, progress)));
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private static final class ThemeBackground extends AbstractWidget {
        private final ThemePickerScreen owner;
        private ThemeBackground(ThemePickerScreen owner) {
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

    private static final class PaletteCard extends AbstractWidget {
        private final int index;
        private float hover;
        private float reveal;
        private int ageTicks;
        private PaletteCard(int x, int y, int width, int height, int index) {
            super(x, y, width, height, Component.literal(NexusTheme.name(index)));
            this.index = index;
        }
        private void animate() {
            hover += ((isHovered() ? 1.0F : 0.0F) - hover) * 0.24F;
            ageTicks++;
            float target = Math.max(0.0F, Math.min(1.0F, (ageTicks - index * 1.1F) / 8.0F));
            reveal += (target - reveal) * 0.30F;
        }
        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            int accent = NexusTheme.color(index, 0);
            boolean selected = NexusTheme.selectedIndex() == index;
            int background = selected ? 0xE1263A3C : 0xD817242B;
            graphics.fill(getX(), getY(), getX() + width, getY() + height,
                    fade(blend(background, 0xF024383A, hover), reveal));
            graphics.fill(getX(), getY(), getX() + 3, getY() + height,
                    fade(accent, reveal));
            graphics.outline(getX(), getY(), width, height,
                    fade(selected ? accent : blend(0xFF35474C, accent, hover * 0.6F), reveal));

            int swatchY = getY() + 12;
            int swatchWidth = Math.max(20, width - 24);
            int swatchHeight = 13;
            graphics.fillGradient(getX() + 12, swatchY, getX() + 12 + swatchWidth,
                    swatchY + swatchHeight, fade(NexusTheme.color(index, 0), reveal),
                    fade(NexusTheme.color(index, 1), reveal));
            graphics.fill(getX() + 12, swatchY + swatchHeight + 3,
                    getX() + 12 + swatchWidth / 3, swatchY + swatchHeight + 5,
                    fade(NexusTheme.color(index, 2), reveal));
            String label = NexusTheme.name(index);
            graphics.text(Minecraft.getInstance().font, label, getX() + 12, getY() + 43,
                    fade(0xFFE4EFEB, reveal), true);
            if (selected) {
                graphics.text(Minecraft.getInstance().font, "ACTIVE",
                        getX() + width - Minecraft.getInstance().font.width("ACTIVE") - 9,
                        getY() + 43, fade(accent, reveal), true);
            }
        }
        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            NexusTheme.select(index);
        }
        @Override
        protected void updateWidgetNarration(NarrationElementOutput builder) {}
    }

    private static final class ThemeBackButton extends AbstractWidget {
        private final ThemePickerScreen owner;
        private float hover;
        private float reveal;
        private ThemeBackButton(int x, int y, int width, int height, ThemePickerScreen owner) {
            super(x, y, width, height, Component.literal("BACK"));
            this.owner = owner;
        }
        private void animate() {
            hover += ((isHovered() ? 1.0F : 0.0F) - hover) * 0.25F;
            reveal += (1.0F - reveal) * 0.28F;
        }
        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            int bg = blend(0xFF1A282E, 0xFF28423F, hover);
            graphics.fill(getX(), getY(), getX() + width, getY() + height, fade(bg, reveal));
            graphics.outline(getX(), getY(), width, height, fade(NexusTheme.accent(), reveal));
            String text = "BACK";
            var font = Minecraft.getInstance().font;
            graphics.text(font, text, getX() + (width - font.width(text)) / 2,
                    getY() + (height - font.lineHeight) / 2,
                    fade(0xFFEAF4F1, reveal), true);
        }
        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            Minecraft.getInstance().setScreenAndShow(owner.parent);
        }
        @Override
        protected void updateWidgetNarration(NarrationElementOutput builder) {}
    }

    private static int blend(int from, int to, float amount) {
        float t = Math.max(0.0F, Math.min(1.0F, amount));
        int a = Math.round(((from >>> 24) & 255) + ((((to >>> 24) & 255) - ((from >>> 24) & 255)) * t));
        int r = Math.round(((from >>> 16) & 255) + ((((to >>> 16) & 255) - ((from >>> 16) & 255)) * t));
        int g = Math.round(((from >>> 8) & 255) + ((((to >>> 8) & 255) - ((from >>> 8) & 255)) * t));
        int b = Math.round((from & 255) + (((to & 255) - (from & 255)) * t));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
}

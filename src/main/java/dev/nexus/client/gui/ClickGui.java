package dev.nexus.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nexus.client.NexusClient;
import dev.nexus.client.admin.AdminToolsScreen;
import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import dev.nexus.client.module.NumberSetting;
import dev.nexus.client.module.BooleanSetting;
import dev.nexus.client.module.ModeSetting;
import dev.nexus.client.module.Setting;
import dev.nexus.client.module.SettingsManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class ClickGui {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nexus", "clickgui"));

    private static final KeyMapping OPEN_GUI = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.nexus.open_click_gui", InputConstants.Type.KEYBOARD,
                    344, CATEGORY));

    private static boolean nexusScreenOpen;

    private ClickGui() {}

    public static void markExternalScreenOpen() { nexusScreenOpen = true; }
    public static void markExternalScreenClosed() { nexusScreenOpen = false; }

    public static void initialize() {
        // Keep the requested default shortcut deterministic even if an old keybind was saved.
        OPEN_GUI.setKey(InputConstants.Type.KEYBOARD.getOrCreate(344));
        KeyMapping.resetMapping();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GUI.consumeClick()) {
                if (client.player == null) continue;
                // Right Shift is a true open/close toggle for every NEXUS screen,
                // including module settings, Theme Studio and server utilities.
                if (nexusScreenOpen) {
                    nexusScreenOpen = false;
                    client.setScreenAndShow(null);
                } else {
                    nexusScreenOpen = true;
                    client.setScreenAndShow(new ClickGuiScreen());
                }
            }
        });
    }

    private static final class ClickGuiScreen extends Screen {
        private static final int SIDEBAR_WIDTH = 202;
        private static final int CARD_HEIGHT = 54;
        private static final int CARD_GAP = 11;
        private static ModuleCategory rememberedCategory = ModuleCategory.MOVEMENT;
        private static String rememberedSearchQuery = "";
        private static String rememberedSearchDraft = "";
        private static final EnumMap<ModuleCategory, Integer> CATEGORY_SCROLL =
                new EnumMap<>(ModuleCategory.class);

        private ModuleCategory selected = rememberedCategory;
        private int scrollRow;
        private int panelLeft;
        private int panelTop;
        private int panelWidth;
        private int panelHeight;
        private int contentLeft;
        private int contentWidth;
        private int contentTop;
        private int footerY;
        private int rowsPerPage;
        private int columns;
        private int totalRows;
        private int visibleModuleCount;
        private String searchQuery = rememberedSearchQuery;
        private String searchDraft = rememberedSearchDraft;
        private EditBox searchField;
        private float openProgress = 0.0F;
        private float ambientPhase;
        private float contentProgress = 1.0F;
        private int selectedCategoryX;
        private int selectedCategoryY;
        private int selectedCategoryWidth;
        private int selectedCategoryHeight;

        private ClickGuiScreen() {
            super(Component.literal("NEXUS // CONTROL CENTER"));
            scrollRow = CATEGORY_SCROLL.getOrDefault(selected, 0);
        }

        @Override
        protected void init() {
            clearWidgets();
            // Keep the entire panel inside the actual window, even at small GUI scales.
            panelWidth = Math.min(1040, Math.max(260, this.width - 32));
            panelHeight = Math.min(700, Math.max(260, this.height - 32));
            panelLeft = (this.width - panelWidth) / 2;
            panelTop = (this.height - panelHeight) / 2;

            int sidebar = Math.min(SIDEBAR_WIDTH, Math.max(100, panelWidth / 3));
            contentLeft = panelLeft + sidebar + 24;
            contentWidth = Math.max(100, panelWidth - sidebar - 42);
            boolean compactSearch = contentWidth < 230;
            contentTop = panelTop + (compactSearch ? 148 : 122);
            footerY = panelTop + panelHeight - 38;
            columns = contentWidth >= 650 ? 3 : contentWidth >= 390 ? 2 : 1;
            rowsPerPage = Math.max(1, (footerY - contentTop - 12) / (CARD_HEIGHT + CARD_GAP));

            addRenderableWidget(new NexusPanelBackground(this));

            int categoryTop = panelTop + 66;
            int categoryBottom = footerY - 38;
            ModuleCategory[] categories = java.util.Arrays.stream(ModuleCategory.values())
                    .filter(category -> !NexusClient.modules().inCategory(category).isEmpty())
                    .toArray(ModuleCategory[]::new);
            int categoryCount = categories.length;
            int availableCategoryHeight = Math.max(1, categoryBottom - categoryTop);
            int categoryColumns = 1;
            int categoryRows = (categoryCount + categoryColumns - 1) / categoryColumns;
            int categoryStep = Math.max(1, Math.min(36, availableCategoryHeight / categoryRows));
            int categoryGap = 6;
            int categoryWidth = categoryColumns == 1 ? sidebar - 28
                    : (sidebar - 28 - categoryGap) / 2;
            for (int index = 0; index < categoryCount; index++) {
                ModuleCategory category = categories[index];
                var categoryModules = NexusClient.modules().inCategory(category);
                long enabledCount = categoryModules.stream().filter(Module::isEnabled).count();
                String categoryStatus = enabledCount + "/" + categoryModules.size();
                int categoryColumn = index / categoryRows;
                int categoryRow = index % categoryRows;
                int categoryX = panelLeft + 14 + categoryColumn * (categoryWidth + categoryGap);
                int categoryY = categoryTop + categoryRow * categoryStep;
                if (category == selected) {
                    selectedCategoryX = categoryX;
                    selectedCategoryY = categoryY;
                    selectedCategoryWidth = categoryWidth;
                    selectedCategoryHeight = Math.max(12, categoryStep - 2);
                }
                addRenderableWidget(new NexusButton(
                        categoryX, categoryY, categoryWidth, Math.max(12, categoryStep - 2),
                        categoryLabel(category, categoryColumns > 1, categoryWidth < 45),
                        categoryWidth < 45 ? "" : categoryStatus,
                        () -> selected == category,
                        () -> {
                            preserveSearchBeforeRebuild();
                            CATEGORY_SCROLL.put(selected, scrollRow);
                            selected = category;
                            rememberedCategory = category;
                            scrollRow = CATEGORY_SCROLL.getOrDefault(category, 0);
                            contentProgress = 0.0F;
                            rebuildWidgets();
                        },
                        categoryAccent(category), false, false
                ));
            }

            int resetWidth = 48;
            int applyWidth = 50;
            int searchGap = 5;
            int searchY = panelTop + 94;
            int inputWidth = compactSearch ? contentWidth
                    : Math.max(32, contentWidth - resetWidth - applyWidth - searchGap * 2);
            searchField = new EditBox(this.font, contentLeft, searchY, inputWidth, 22,
                    Component.literal("Search modules"));
            searchField.setMaxLength(64);
            searchField.setValue(searchDraft);
            searchField.setBordered(false);
            searchField.setTextColor(0xFFEAF0FC);
            searchField.setSuggestion("search every module...");
            addRenderableWidget(searchField);
            if (compactSearch) {
                addRenderableWidget(new NexusButton(contentLeft, searchY + 25, applyWidth, 20,
                        "SEARCH", "", () -> false, this::applySearch,
                        NexusTheme.accent(), false, false));
                addRenderableWidget(new NexusButton(contentLeft + applyWidth + searchGap,
                        searchY + 25, resetWidth, 20,
                        "RESET", "", () -> false, this::clearSearch,
                        0xFF6E858A, false, false));
            } else {
                int applyX = contentLeft + inputWidth + searchGap;
                addRenderableWidget(new NexusButton(applyX, searchY, applyWidth, 22,
                        "SEARCH", "", () -> false, this::applySearch,
                        NexusTheme.secondary(), false, false));
                int resetX = applyX + applyWidth + searchGap;
                addRenderableWidget(new NexusButton(resetX, searchY, resetWidth, 22,
                        "RESET", "", () -> false, this::clearSearch,
                        NexusTheme.tertiary(), false, false));
            }

            String needle = searchQuery.toLowerCase(Locale.ROOT);
            String[] searchTerms = needle.isEmpty() ? new String[0] : needle.split("\\s+");
            List<Module> sourceModules = needle.isEmpty()
                    ? new ArrayList<>(NexusClient.modules().inCategory(selected))
                    : new ArrayList<>(NexusClient.modules().all());
            List<Module> modules = new ArrayList<>(sourceModules.stream()
                    .filter(module -> {
                        if (searchTerms.length == 0) return true;
                        String searchable = (module.name() + " " + module.description() + " "
                                + module.category().name()).toLowerCase(Locale.ROOT);
                        for (String term : searchTerms) {
                            if (!searchable.contains(term)) return false;
                        }
                        return true;
                    })
                    .toList());
            modules.sort(Comparator.comparing(Module::name, String.CASE_INSENSITIVE_ORDER));
            visibleModuleCount = modules.size();
            totalRows = Math.max(1, (modules.size() + columns - 1) / columns);
            scrollRow = Math.max(0, Math.min(scrollRow, Math.max(0, totalRows - rowsPerPage)));

            int start = scrollRow * columns;
            int end = Math.min(modules.size(), start + rowsPerPage * columns);
            int cardAreaWidth = Math.max(88, contentWidth - (totalRows > rowsPerPage ? 10 : 0));
            int cardWidth = Math.max(88, (cardAreaWidth - (columns - 1) * 9) / columns);
            for (int index = start; index < end; index++) {
                Module module = modules.get(index);
                int local = index - start;
                int col = local % columns;
                int row = local / columns;
                int x = contentLeft + col * (cardWidth + 9);
                int y = contentTop + row * (CARD_HEIGHT + CARD_GAP);
                int accent = categoryAccent(module.category());
                int optionsWidth = cardWidth >= 150 ? 30 : 22;
                int moduleBodyWidth = Math.max(48, cardWidth - optionsWidth - 8);
                addRenderableWidget(new NexusButton(
                        x, y, moduleBodyWidth, CARD_HEIGHT,
                        module.name(), module.description(),
                        module::isEnabled, () -> {
                            module.toggle();
                            SettingsManager.save(NexusClient.modules());
                        }, accent, true, true
                ));
                if (!module.settings().isEmpty()) {
                    addRenderableWidget(new NexusButton(
                            x + cardWidth - optionsWidth, y + 14, optionsWidth, 26,
                            optionsWidth >= 30 ? "CFG" : "⚙", "", () -> false,
                            () -> Minecraft.getInstance().setScreenAndShow(
                                    new ModuleSettingsScreen(module, this)),
                            NexusTheme.secondary(), false, false
                    ));
                }
            }

            addRenderableWidget(new NexusButton(panelLeft + 14, footerY, sidebar - 28, 26,
                    "ADMIN TOOLS", "", () -> false,
                    () -> Minecraft.getInstance().setScreenAndShow(new AdminToolsScreen(this)),
                    NexusTheme.secondary(), false, false));

            addRenderableWidget(new NexusButton(contentLeft, footerY, 104, 26,
                    "THEME STUDIO", NexusTheme.name(), () -> false,
                    () -> Minecraft.getInstance().setScreenAndShow(new ThemePickerScreen(this)),
                    NexusTheme.accent(), false, false));

            int closeWidth = 82;
            int closeX = panelLeft + panelWidth - closeWidth - 14;
            addRenderableWidget(new NexusButton(closeX, footerY, closeWidth, 26,
                    "CLOSE", "ESC", () -> false, () -> {
                        nexusScreenOpen = false;
                        Minecraft.getInstance().setScreenAndShow(null);
                    },
                    0xFFFF8B8B, false, false));
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY,
                                     double horizontalAmount, double verticalAmount) {
            int contentBottom = footerY - 12;
            if (mouseX >= contentLeft && mouseX <= contentLeft + contentWidth
                    && mouseY >= contentTop && mouseY <= contentBottom
                    && totalRows > rowsPerPage) {
                int maxScroll = totalRows - rowsPerPage;
                int next = Math.max(0, Math.min(maxScroll,
                        scrollRow - (int) Math.signum(verticalAmount)));
                if (next != scrollRow) {
                    preserveSearchBeforeRebuild();
                    scrollRow = next;
                    rebuildWidgets();
                }
                return true;
            }
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        private void drawPanel(GuiGraphicsExtractor graphics) {
            float easedOpen = easeOutCubic(openProgress);
            // Dim the world immediately; only the dashboard itself animates in.
            graphics.fill(0, 0, width, height, 0xD8091014);
            graphics.fill(panelLeft - 3, panelTop - 3, panelLeft + panelWidth + 3,
                    panelTop + panelHeight + 3, fade(0x303F1B5B, easedOpen));
            graphics.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight,
                    fade(0xF2151E26, easedOpen));
            graphics.outline(panelLeft, panelTop, panelWidth, panelHeight,
                    fade(0xFF624080, easedOpen));
            graphics.fillGradient(panelLeft + 1, panelTop + 1, panelLeft + panelWidth - 1,
                    panelTop + 3, fade(NexusTheme.accent(), easedOpen),
                    fade(NexusTheme.secondary(), easedOpen));
            graphics.fillGradient(panelLeft + 1, panelTop + 1,
                    panelLeft + panelWidth - 1, panelTop + 58,
                    fade(0xFF241A35, easedOpen), fade(0xFF100D1A, easedOpen));
            graphics.fill(panelLeft + 16, panelTop + 17, panelLeft + 20, panelTop + 43,
                    fade(NexusTheme.accent(), easedOpen));
            for (int i = 0; i < 16; i++) {
                float phase = ambientPhase * (0.42F + (i % 3) * 0.12F) + i * 1.71F;
                int px = panelLeft + 28 + Math.floorMod(i * 83, Math.max(1, panelWidth - 56));
                int py = panelTop + 8 + Math.floorMod(i * 17, 44);
                int drift = Math.round((float) Math.sin(phase) * 3.0F);
                int alpha = Math.round((18 + 22 * (0.5F + 0.5F * (float) Math.sin(phase))) * easedOpen);
                graphics.fill(px + drift, py, px + drift + 2, py + 2, (alpha << 24) | (NexusTheme.accent() & 0x00FFFFFF));
            }
            int sheenX = panelLeft + 20 + (int) ((0.5 + 0.5 * Math.sin(ambientPhase)) * Math.max(1, panelWidth - 80));
            graphics.fillGradient(Math.max(panelLeft + 1, sheenX - 34), panelTop + 2,
                    Math.min(panelLeft + panelWidth - 1, sheenX + 34), panelTop + 56,
                    fade(NexusTheme.glow(), easedOpen * 0.35F), fade(NexusTheme.glow(), easedOpen));
            graphics.text(font, "NEXUS", panelLeft + 30, panelTop + 15, fade(0xFFF4FAF8, easedOpen), true);
            graphics.text(font, "CLIENT CONTROL  /  MODULE DECK", panelLeft + 30, panelTop + 32, fade(0xFFC7B4DF, easedOpen), true);
            long activeCount = NexusClient.modules().all().stream().filter(Module::isEnabled).count();
            String live = activeCount + " ACTIVE  ·  " + NexusClient.modules().all().size() + " TOTAL";
            int liveX = panelLeft + panelWidth - font.width(live) - 30;
            graphics.fill(liveX - 9, panelTop + 15,
                    panelLeft + panelWidth - 12, panelTop + 37, fade(0xA51A1326, easedOpen));
            graphics.outline(liveX - 9, panelTop + 15,
                    panelLeft + panelWidth - liveX - 3, 22, fade(0xFF50356A, easedOpen));
            graphics.fill(liveX - 3, panelTop + 23, liveX + 2, panelTop + 28,
                    fade(NexusTheme.accent(), easedOpen));
            graphics.text(font, live, liveX + 7, panelTop + 22,
                    fade(NexusTheme.accent(), easedOpen), true);

            int sidebar = contentLeft - panelLeft - 24;
            graphics.fill(panelLeft + 1, panelTop + 59, panelLeft + sidebar,
                    panelTop + panelHeight - 1, 0x9C10191F);
            graphics.fill(panelLeft + sidebar, panelTop + 59,
                    panelLeft + sidebar + 1, panelTop + panelHeight - 1, 0xFF352447);
            // Fine technical grid gives the dark surface depth without competing with cards.
            for (int gx = contentLeft + 18; gx < contentLeft + contentWidth; gx += 42) {
                graphics.fill(gx, contentTop - 3, gx + 1, footerY - 13, 0x101D3437);
            }
            for (int gy = contentTop + 20; gy < footerY - 12; gy += 42) {
                graphics.fill(contentLeft, gy, contentLeft + contentWidth, gy + 1, 0x101D3437);
            }
            graphics.text(font, "CATEGORIES", panelLeft + 16, panelTop + 48, 0xFFB2A5C4, true);
            if (selectedCategoryWidth > 0) {
                graphics.fill(selectedCategoryX - 3, selectedCategoryY + 3,
                        selectedCategoryX - 1, selectedCategoryY + selectedCategoryHeight - 3,
                        fade(NexusTheme.accent(), easeOutCubic(contentProgress)));
            }

            String heading = searchQuery.isEmpty()
                    ? shortName(selected).toUpperCase() + "  /  MODULES"
                    : "SEARCH  /  ALL MODULES";
            graphics.text(font, heading, contentLeft, panelTop + 65, 0xFFEAF0FC, true);
            String subheading = searchQuery.isEmpty()
                    ? visibleModuleCount + " modules in this category"
                    : visibleModuleCount + " matches across all categories";
            graphics.text(font, subheading, contentLeft, panelTop + 77, 0xFF8F9FB8, true);
            graphics.horizontalLine(contentLeft, panelTop + 84,
                    contentLeft + contentWidth, 0xFF352447);
            graphics.fill(contentLeft, panelTop + 92, contentLeft + contentWidth,
                    panelTop + 118, 0xA9162229);
            graphics.outline(contentLeft, panelTop + 92, contentWidth, 26, 0xFF50386A);
            if (visibleModuleCount == 0) {
                graphics.text(font, "NO MATCHES  /  TRY ANOTHER SEARCH",
                        contentLeft + 12, contentTop + 18, 0xFF9EACC4, true);
            }
            if (totalRows > rowsPerPage) {
                int trackX = contentLeft + contentWidth - 4;
                int trackTop = contentTop;
                int trackHeight = Math.max(1, footerY - 12 - contentTop);
                int thumbHeight = Math.max(18, trackHeight * rowsPerPage / totalRows);
                int maxScroll = totalRows - rowsPerPage;
                int thumbTravel = trackHeight - thumbHeight;
                int thumbY = trackTop + (maxScroll == 0 ? 0
                        : thumbTravel * scrollRow / maxScroll);
                graphics.fill(trackX, trackTop, trackX + 3, trackTop + trackHeight, 0x805B3B76);
                graphics.fill(trackX, thumbY, trackX + 3, thumbY + thumbHeight, NexusTheme.accent());
            }

            graphics.horizontalLine(panelLeft + 14, footerY - 8,
                    panelLeft + panelWidth - 14, 0xFF3A2A50);
            String browseHint = totalRows > rowsPerPage
                    ? "SCROLL TO BROWSE  ·  " + (scrollRow + 1) + "-" +
                      Math.min(totalRows, scrollRow + rowsPerPage) + " / " + totalRows + " ROWS"
                    : "RIGHT SHIFT  OPEN/CLOSE";
            graphics.text(font, browseHint, panelLeft + 16, footerY - 19, 0xFF74849C, true);
            String themeLabel = "THEME  /  " + NexusTheme.name();
            graphics.text(font, themeLabel,
                    panelLeft + panelWidth - font.width(themeLabel) - 18,
                    footerY - 19, NexusTheme.accent(), true);
        }

        private static String shortName(ModuleCategory category) {
            String name = category.name();
            return name.substring(0, 1) + name.substring(1).toLowerCase();
        }

        private static String categoryLabel(ModuleCategory category, boolean compact,
                                             boolean ultraCompact) {
            if (!compact) return shortName(category).toUpperCase();
            if (ultraCompact) {
                return switch (category) {
                    case COMBAT -> "CBT";
                    case MOVEMENT -> "MOV";
                    case PLAYER -> "PLY";
                    case WORLD -> "WRL";
                    case VISUAL -> "VIS";
                    case EXPLOIT -> "EXP";
                    case MISC -> "MSC";
                };
            }
            return switch (category) {
                case COMBAT -> "COMB";
                case MOVEMENT -> "MOVE";
                case PLAYER -> "PLAY";
                case WORLD -> "WRLD";
                case VISUAL -> "VIS";
                case EXPLOIT -> "EXPL";
                case MISC -> "MISC";
            };
        }

        private static int categoryAccent(ModuleCategory category) {
            return NexusTheme.color(switch (category) {
                case COMBAT -> 0;
                case MOVEMENT -> 1;
                case PLAYER -> 2;
                case WORLD -> 0;
                case VISUAL -> 1;
                case EXPLOIT -> 2;
                case MISC -> 0;
            });
        }

        private void preserveSearchBeforeRebuild() {
            if (searchField != null) {
                searchDraft = searchField.getValue();
                rememberedSearchDraft = searchDraft;
            }
        }

        @Override
        public void onClose() {
            nexusScreenOpen = false;
            preserveSearchBeforeRebuild();
            rememberedCategory = selected;
            rememberedSearchQuery = searchQuery;
            CATEGORY_SCROLL.put(selected, scrollRow);
            super.onClose();
        }

        private void applySearch() {
            searchDraft = searchField == null ? "" : searchField.getValue();
            searchQuery = searchDraft.trim();
            rememberedSearchQuery = searchQuery;
            rememberedSearchDraft = searchDraft;
            scrollRow = 0;
            contentProgress = 0.0F;
            rebuildWidgets();
        }

        private void clearSearch() {
            searchQuery = "";
            searchDraft = "";
            rememberedSearchQuery = "";
            rememberedSearchDraft = "";
            scrollRow = 0;
            contentProgress = 0.0F;
            rebuildWidgets();
        }

        @Override
        public void tick() {
            super.tick();
            openProgress = Math.min(1.0F, openProgress + 0.16F);
            contentProgress = Math.min(1.0F, contentProgress + 0.16F);
            ambientPhase += 0.045F;
            for (var child : children()) if (child instanceof NexusButton button) button.animateFrame();
        }

        private static float easeOutCubic(float value) {
            float t = Math.max(0.0F, Math.min(1.0F, value));
            return 1.0F - (float) Math.pow(1.0F - t, 3.0);
        }

        private static int fade(int color, float progress) {
            int alpha = Math.round(((color >>> 24) & 255) * Math.max(0.0F, Math.min(1.0F, progress)));
            return (color & 0x00FFFFFF) | (alpha << 24);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }

    private static final class ModuleSettingsScreen extends Screen {
        private final Module module;
        private final Screen parent;
        private int scrollOffset;
        private int settingsListTop;
        private int settingsListBottom;
        private int visibleSettings;
        private float openProgress = 0.0F;
        private float ambientPhase;
        private int descriptionLineCount;
        private int descriptionScrollOffset;
        private List<net.minecraft.util.FormattedCharSequence> descriptionLines = List.of();

        private ModuleSettingsScreen(Module module, Screen parent) {
            super(Component.literal("NEXUS // " + module.name() + " SETTINGS"));
            this.module = module;
            this.parent = parent;
        }

        @Override
        protected void init() {
            clearWidgets();
            addRenderableWidget(new SettingsPanelBackground(this));
            int panelWidth = Math.min(600, Math.max(260, width - 32));
            int left = (width - panelWidth) / 2;
            int top = Math.max(16, (height - 340) / 2);
            int descriptionWidth = panelWidth - 32;
            descriptionLines = font.split(Component.literal(module.description()), descriptionWidth);
            descriptionLineCount = Math.max(1, descriptionLines.size());
            descriptionScrollOffset = Math.max(0, Math.min(descriptionScrollOffset,
                    Math.max(0, descriptionLineCount - 4)));
            int rowY = top + 66 + 48 + 12;
            settingsListTop = rowY;
            settingsListBottom = Math.max(rowY + 1, height - 62);
            visibleSettings = Math.max(1, (settingsListBottom - settingsListTop) / 50);
            scrollOffset = Math.max(0, Math.min(scrollOffset,
                    Math.max(0, module.settings().size() - visibleSettings)));

            addRenderableWidget(new NexusButton(left + panelWidth - 86, top, 86, 34,
                    "RESET ALL", "", () -> false, () -> {
                        for (Setting setting : module.settings()) {
                            setting.reset();
                        }
                        SettingsManager.save(NexusClient.modules());
                        rebuildWidgets();
                    }, NexusTheme.tertiary(), false, false));

            if (module.settings().isEmpty()) {
                addRenderableWidget(new NexusButton(left, rowY, panelWidth, 36,
                        "NO SETTINGS AVAILABLE", "", () -> false, () -> {},
                        NexusTheme.tertiary(), false, false));
            }

            int settingEnd = Math.min(module.settings().size(), scrollOffset + visibleSettings);
            for (int settingIndex = scrollOffset; settingIndex < settingEnd; settingIndex++) {
                Setting setting = module.settings().get(settingIndex);
                rowY = settingsListTop + (settingIndex - scrollOffset) * 50;
                int controlWidth = 42;
                int valueWidth = Math.max(72, panelWidth - controlWidth * 2 - 24);
                if (setting instanceof NumberSetting number) {
                    addRenderableWidget(new NexusButton(left, rowY, controlWidth, 36,
                            "−", "", () -> false, () -> {
                                number.decrease();
                                SettingsManager.save(NexusClient.modules());
                                rebuildWidgets();
                            }, NexusTheme.secondary(), false, false));
                    addRenderableWidget(new NexusButton(left + controlWidth + 8, rowY, valueWidth, 36,
                            number.name() + "  /  " + number.displayValue(),
                            number.description() + "  ·  SCROLL TO ADJUST",
                            () -> false, () -> {}, NexusTheme.accent(), false, false, number));
                    addRenderableWidget(new NexusButton(left + controlWidth + 16 + valueWidth,
                            rowY, controlWidth, 36, "+", "", () -> false, () -> {
                                number.increase();
                                SettingsManager.save(NexusClient.modules());
                                rebuildWidgets();
                            }, NexusTheme.secondary(), false, false));
                } else if (setting instanceof BooleanSetting toggle) {
                    addRenderableWidget(new NexusButton(left, rowY, panelWidth, 36,
                            toggle.name(), toggle.value() ? "ON" : "OFF",
                            toggle::value, () -> {
                                toggle.toggle();
                                SettingsManager.save(NexusClient.modules());
                                rebuildWidgets();
                            }, NexusTheme.accent(), false, false));
                } else if (setting instanceof ModeSetting mode) {
                    addRenderableWidget(new NexusButton(left, rowY, controlWidth, 36,
                            "‹", "", () -> false, () -> {
                                mode.previous();
                                SettingsManager.save(NexusClient.modules());
                                rebuildWidgets();
                            }, NexusTheme.secondary(), false, false));
                    addRenderableWidget(new NexusButton(left + controlWidth + 8, rowY, valueWidth, 36,
                            mode.name() + "  /  " + mode.value(),
                            mode.description() + "  ·  SCROLL TO CHANGE",
                            () -> false, () -> {}, NexusTheme.accent(), false, false));
                    addRenderableWidget(new NexusButton(left + controlWidth + 16 + valueWidth,
                            rowY, controlWidth, 36, "›", "", () -> false, () -> {
                                mode.next();
                                SettingsManager.save(NexusClient.modules());
                                rebuildWidgets();
                            }, NexusTheme.secondary(), false, false));
                }
            }

            addRenderableWidget(new NexusButton(left, Math.max(top + 118, height - 48),
                    panelWidth, 30, "BACK TO MODULES", "ESC",
                    () -> false, this::onClose, 0xFFFF8B8B, false, false));
        }

        @Override
        public boolean mouseScrolled(double mouseX, double mouseY,
                                     double horizontalAmount, double verticalAmount) {
            int left = (width - Math.min(600, Math.max(260, width - 32))) / 2;
            int top = Math.max(16, (height - 340) / 2);
            int descriptionTop = top + 62;
            int descriptionBottom = descriptionTop + 48;
            if (mouseX >= left && mouseX <= width - left
                    && mouseY >= descriptionTop && mouseY <= descriptionBottom
                    && descriptionLineCount > 4) {
                descriptionScrollOffset = Math.max(0, Math.min(descriptionLineCount - 4,
                        descriptionScrollOffset - (int) Math.signum(verticalAmount)));
                return true;
            }
            if (mouseX >= left && mouseX <= width - left
                    && mouseY >= settingsListTop && mouseY <= settingsListBottom) {
                int settingIndex = scrollOffset
                        + Math.max(0, (int) (mouseY - settingsListTop) / 50);
                if (settingIndex < module.settings().size()) {
                    int rowTop = settingsListTop + (settingIndex - scrollOffset) * 50;
                    if (mouseY >= rowTop && mouseY <= rowTop + 36) {
                        Setting setting = module.settings().get(settingIndex);
                        if (setting instanceof NumberSetting number) {
                            if (verticalAmount > 0) number.increase();
                            else if (verticalAmount < 0) number.decrease();
                            else return true;
                            SettingsManager.save(NexusClient.modules());
                            rebuildWidgets();
                            return true;
                        }
                        if (setting instanceof ModeSetting mode) {
                            if (verticalAmount > 0) mode.next();
                            else if (verticalAmount < 0) mode.previous();
                            else return true;
                            SettingsManager.save(NexusClient.modules());
                            rebuildWidgets();
                            return true;
                        }
                    }
                }
                if (module.settings().size() > visibleSettings) {
                    int maxScroll = module.settings().size() - visibleSettings;
                    int next = Math.max(0, Math.min(maxScroll,
                            scrollOffset - (int) Math.signum(verticalAmount)));
                    if (next != scrollOffset) {
                        scrollOffset = next;
                        rebuildWidgets();
                    }
                    return true;
                }
            }
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }

        @Override
        public void tick() {
            super.tick();
            openProgress = Math.min(1.0F, openProgress + 0.16F);
            ambientPhase += 0.045F;
            for (var child : children()) if (child instanceof NexusButton button) button.animateFrame();
        }

        private void drawPanel(GuiGraphicsExtractor graphics) {
            float eased = 1.0F - (float) Math.pow(1.0F - openProgress, 3.0);
            int panelWidth = Math.min(600, Math.max(260, width - 32));
            int left = (width - panelWidth) / 2;
            int top = Math.max(16, (height - 340) / 2);
            int panelTop = Math.max(8, top - 14);
            int panelBottom = Math.max(panelTop + 120, height - 18);
            graphics.fillGradient(0, 0, width, height,
                    fade(0xE6091014, eased), fade(0xF20D151B, eased));
            graphics.fill(left, panelTop, left + panelWidth, panelBottom,
                    fade(0xF2151E26, eased));
            graphics.outline(left, panelTop, panelWidth, panelBottom - panelTop,
                    fade(0xFF46305C, eased));
            graphics.fillGradient(left + 1, panelTop + 1, left + panelWidth - 1,
                    panelTop + 55, fade(0xFF241A35, eased), fade(0xFF100D1A, eased));
            graphics.fill(left + 15, panelTop + 14, left + 19, panelTop + 40,
                    fade(NexusTheme.accent(), eased));
            int sheenX = left + 20 + (int) ((0.5 + 0.5 * Math.sin(ambientPhase))
                    * Math.max(1, panelWidth - 80));
            graphics.fillGradient(Math.max(left + 1, sheenX - 30), panelTop + 2,
                    Math.min(left + panelWidth - 1, sheenX + 30), panelTop + 53,
                    fade(0x087FE0D0, eased), fade(NexusTheme.glow(), eased));
            graphics.text(font, module.name().toUpperCase() + "  /  CONFIGURATION",
                    left + 29, panelTop + 19, fade(0xFFF0F7F5, eased), true);
            graphics.horizontalLine(left + 14, panelTop + 56,
                    left + panelWidth - 14, fade(0xFF352447, eased));
            int descriptionY = panelTop + 64;
            int descriptionEnd = Math.min(descriptionLines.size(), descriptionScrollOffset + 4);
            for (int line = descriptionScrollOffset; line < descriptionEnd; line++) {
                graphics.text(font, descriptionLines.get(line), left + 16,
                        descriptionY + (line - descriptionScrollOffset) * 10,
                        fade(0xFFB5A4C8, eased));
            }
            if (descriptionLineCount > 4) {
                String hint = "SCROLL DESCRIPTION  /  " + (descriptionScrollOffset + 1)
                        + "-" + descriptionEnd + " OF " + descriptionLineCount;
                graphics.text(font, hint, left + panelWidth - font.width(hint) - 16,
                        panelTop + 52, fade(NexusTheme.accent(), eased), true);
            }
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
    }

    private static final class SettingsPanelBackground extends AbstractWidget {
        private final ModuleSettingsScreen owner;

        private SettingsPanelBackground(ModuleSettingsScreen owner) {
            super(0, 0, owner.width, owner.height, Component.empty());
            this.owner = owner;
            this.active = false;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            owner.drawPanel(graphics);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput builder) {
            // Decorative background; no narration needed.
        }
    }

    private static final class NexusPanelBackground extends AbstractWidget {
        private final ClickGuiScreen owner;

        private NexusPanelBackground(ClickGuiScreen owner) {
            super(0, 0, owner.width, owner.height, Component.empty());
            this.owner = owner;
            this.active = false;
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            owner.drawPanel(graphics);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput builder) {
            // Decorative background; no narration needed.
        }
    }

    private static final class NexusButton extends AbstractWidget {
        private final String label;
        private final String hint;
        private final BooleanSupplier active;
        private final Runnable action;
        private final int accent;
        private final boolean moduleCard;
        private final boolean showStatePill;
        private float hover;
        private float reveal;
        private float selectedProgress;
        private float numberProgress;
        private int ageTicks;
        private final int revealDelay;

        private NumberSetting numberSetting;

        private NexusButton(int x, int y, int width, int height, String label, String hint,
                            BooleanSupplier active, Runnable action, int accent,
                            boolean moduleCard, boolean showStatePill) {
            this(x, y, width, height, label, hint, active, action, accent,
                    moduleCard, showStatePill, null);
        }

        private NexusButton(int x, int y, int width, int height, String label, String hint,
                            BooleanSupplier active, Runnable action, int accent,
                            boolean moduleCard, boolean showStatePill, NumberSetting numberSetting) {
            super(x, y, width, height, Component.literal(label));
            this.numberSetting = numberSetting;
            this.label = label;
            this.hint = hint;
            this.active = active;
            this.action = action;
            this.accent = accent;
            this.moduleCard = moduleCard;
            this.showStatePill = showStatePill;
            this.selectedProgress = active.getAsBoolean() ? 1.0F : 0.0F;
            this.numberProgress = numberSetting == null ? 0.0F : numberSettingProgress(numberSetting);
            this.revealDelay = Math.min(14, Math.max(0, (y - 80) / 22)
                    + Math.max(0, (x % 97) / 48));
        }

        private void animateFrame() {
            float targetHover = isHovered() ? 1.0F : 0.0F;
            hover += (targetHover - hover) * 0.24F;
            ageTicks++;
            float targetReveal = Math.max(0.0F, Math.min(1.0F, (ageTicks - revealDelay) / 7.0F));
            reveal += (targetReveal - reveal) * 0.32F;
            float targetSelected = active.getAsBoolean() ? 1.0F : 0.0F;
            selectedProgress += (targetSelected - selectedProgress) * 0.22F;
            if (numberSetting != null) {
                float targetNumber = numberSettingProgress(numberSetting);
                numberProgress += (targetNumber - numberProgress) * 0.24F;
                if (Math.abs(targetNumber - numberProgress) < 0.001F) numberProgress = targetNumber;
            }
        }

        private static float numberSettingProgress(NumberSetting setting) {
            double range = setting.max() - setting.min();
            if (range <= 0.0) return 1.0F;
            return (float) Math.max(0.0, Math.min(1.0,
                    (setting.value() - setting.min()) / range));
        }

        @Override
        protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
            boolean selected = active.getAsBoolean();
            int base = blend(0xD1100D1A, 0xE01E142B, selectedProgress);
            int hovered = blend(0xEE241832, 0xF02D1B40, selectedProgress);
            int background = blend(base, hovered, hover);
            background = blend(0x00141E26, background, reveal);
            graphics.fillGradient(getX(), getY(), getX() + width, getY() + height,
                    fade(blend(background, 0xFF21152E, selectedProgress * 0.22F), reveal),
                    fade(blend(background, 0xFF101722, selectedProgress * 0.18F), reveal));
            graphics.fill(getX(), getY(), getX() + 3, getY() + height,
                    fade(blend(0xFF49305F, accent, selectedProgress), reveal));
            graphics.fillGradient(getX() + 4, getY() + 1, getX() + width - 2,
                    getY() + 2, fade(accent, reveal * (0.12F + hover * 0.5F)),
                    fade(accent, reveal * 0.025F));
            graphics.outline(getX(), getY(), width, height,
                    fade(blend(0x70495B60, 0xAA000000 | (accent & 0x00FFFFFF), selectedProgress), reveal));
            graphics.fillGradient(getX() + 4, getY() + 1, getX() + width - 4,
                    getY() + 2, fade(accent, reveal * (0.10F + hover * 0.42F + selectedProgress * 0.24F)),
                    fade(accent, reveal * (0.02F + hover * 0.12F)));

            var font = Minecraft.getInstance().font;
            if (moduleCard) {
                // Reserve the right edge for the CFG button and enabled-state pill.
                String title = trim(font, label, Math.max(20, width - 62));
                graphics.text(font, title, getX() + 12, getY() + 11, fade(0xFFF0F7F5, reveal), true);
                String detail = trim(font, hint, Math.max(20, width - 68));
                graphics.text(font, detail, getX() + 12, getY() + 34, fade(0xFFB2A5C4, reveal), true);
                if (showStatePill) {
                    String state = selected ? "ON" : "OFF";
                    int pillWidth = 34;
                    int pillX = getX() + width - pillWidth - 9;
                    int pillColor = blend(0xFF281C38, 0xFF632B8A, selectedProgress);
                    graphics.fill(pillX, getY() + 19, pillX + pillWidth, getY() + 38, pillColor);
                    graphics.outline(pillX, getY() + 19, pillWidth, 19,
                            selected ? 0xFFB45CFF : 0xFF59436F);
                    graphics.text(font, state,
                            pillX + (pillWidth - font.width(state)) / 2,
                            getY() + 25, fade(blend(0xFFBBA6D2, 0xFFE0B5FF, selectedProgress), reveal), true);
                }
            } else {
                int textY = getY() + (height - font.lineHeight) / 2;
                int labelSpace = hint == null || hint.isEmpty()
                        ? width - 20 : Math.max(20, width - font.width(hint) - 34);
                String visibleLabel = trim(font, label, labelSpace);
                graphics.text(font, visibleLabel, getX() + 10, textY,
                        fade(selected ? 0xFFF4FAF8 : 0xFFD8E3E0, reveal), true);
                if (hint != null && !hint.isEmpty()) {
                    int hintSpace = width - font.width(visibleLabel) - 28;
                    if (hintSpace >= font.width("...")) {
                        String detail = trim(font, hint, hintSpace);
                        graphics.text(font, detail,
                                getX() + width - font.width(detail) - 9,
                                textY, fade(0xFFBBA6D2, reveal), true);
                    }
                }
                if (numberSetting != null) {
                    float progress = numberProgress;
                    int trackLeft = getX() + 10;
                    int trackRight = getX() + width - 10;
                    int trackY = getY() + height - 4;
                    graphics.fill(trackLeft, trackY, trackRight, trackY + 2,
                            fade(0xFF493A5C, reveal));
                    int fillRight = trackLeft + Math.round((trackRight - trackLeft) * progress);
                    if (fillRight > trackLeft) {
                        graphics.fillGradient(trackLeft, trackY, fillRight, trackY + 2,
                                fade(NexusTheme.accent(), reveal),
                                fade(NexusTheme.glow(), reveal));
                    }
                }
            }
        }

        @Override
        public void onClick(MouseButtonEvent event, boolean doubleClick) {
            action.run();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput builder) {
            // The visible label is also exposed through the widget's component.
        }

        private static String trim(net.minecraft.client.gui.Font font, String text, int maxWidth) {
            if (maxWidth <= 0) return "";
            if (font.width(text) <= maxWidth) return text;

            String ellipsis = "...";
            if (font.width(ellipsis) > maxWidth) return "";

            String shortened = text;
            while (!shortened.isEmpty() && font.width(shortened + ellipsis) > maxWidth) {
                shortened = shortened.substring(0, shortened.length() - 1);
            }
            return shortened + ellipsis;
        }

        private static int fade(int color, float progress) {
            int alpha = Math.round(((color >>> 24) & 255)
                    * Math.max(0.0F, Math.min(1.0F, progress)));
            return (color & 0x00FFFFFF) | (alpha << 24);
        }

        private static int blend(int from, int to, float amount) {
            float t = Math.max(0.0F, Math.min(1.0F, amount));
            int a = (int) (((from >>> 24) & 255) + ((((to >>> 24) & 255) - ((from >>> 24) & 255)) * t));
            int r = (int) (((from >>> 16) & 255) + ((((to >>> 16) & 255) - ((from >>> 16) & 255)) * t));
            int g = (int) (((from >>> 8) & 255) + ((((to >>> 8) & 255) - ((from >>> 8) & 255)) * t));
            int b = (int) ((from & 255) + (((to & 255) - (from & 255)) * t));
            return (a << 24) | (r << 16) | (g << 8) | b;
        }
    }
}

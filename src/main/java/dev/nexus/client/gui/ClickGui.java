package dev.nexus.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import dev.nexus.client.NexusClient;
import dev.nexus.client.module.Module;
import dev.nexus.client.module.ModuleCategory;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public final class ClickGui {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nexus", "clickgui"));

    private static final KeyMapping OPEN_GUI = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.nexus.open_click_gui", InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_G, CATEGORY));

    private ClickGui() {}

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_GUI.consumeClick()) {
                if (client.player != null) client.setScreenAndShow(new ClickGuiScreen());
            }
        });
    }

    private static final class ClickGuiScreen extends Screen {
        private static final int SIDEBAR_WIDTH = 112;
        private static final int PANEL_MARGIN = 24;
        private static final int MODULE_ROW_HEIGHT = 30;

        private ModuleCategory selected = ModuleCategory.MOVEMENT;
        private int page;
        private final List<Button> moduleButtons = new ArrayList<>();

        private ClickGuiScreen() {
            super(Component.literal("NEXUS // CONTROL CENTER"));
        }

        @Override
        protected void init() {
            moduleButtons.clear();
            int panelWidth = Math.min(760, this.width - PANEL_MARGIN * 2);
            int left = (this.width - panelWidth) / 2;
            int top = 28;
            int bottom = this.height - 44;
            int contentLeft = left + SIDEBAR_WIDTH + 12;
            int contentWidth = panelWidth - SIDEBAR_WIDTH - 12;
            int availableHeight = Math.max(MODULE_ROW_HEIGHT, bottom - top - 92);
            int rowsPerPage = Math.max(1, availableHeight / MODULE_ROW_HEIGHT);
            int columns = contentWidth >= 390 ? 2 : 1;
            int pageSize = rowsPerPage * columns;

            addRenderableWidget(Button.builder(
                    Component.literal("NEXUS  //  CONTROL CENTER"),
                    button -> {}).bounds(left, top - 22, panelWidth, 20).build());

            int categoryY = top + 2;
            for (ModuleCategory category : ModuleCategory.values()) {
                int count = NexusClient.modules().inCategory(category).size();
                String label = (category == selected ? "▶ " : "") + shortName(category) + "  ·  " + count;
                addRenderableWidget(Button.builder(Component.literal(label), button -> {
                    selected = category;
                    page = 0;
                    rebuildWidgets();
                }).bounds(left, categoryY, SIDEBAR_WIDTH, 24).build());
                categoryY += 29;
            }

            List<Module> modules = new ArrayList<>(NexusClient.modules().inCategory(selected));
            int pageCount = Math.max(1, (modules.size() + pageSize - 1) / pageSize);
            page = Math.max(0, Math.min(page, pageCount - 1));

            addRenderableWidget(Button.builder(
                    Component.literal(shortName(selected).toUpperCase() + "  /  MODULES"),
                    button -> {}).bounds(contentLeft, top + 2, contentWidth, 22).build());

            int start = page * pageSize;
            int end = Math.min(modules.size(), start + pageSize);
            int colWidth = columns == 2 ? (contentWidth - 8) / 2 : contentWidth;
            for (int index = start; index < end; index++) {
                Module module = modules.get(index);
                int local = index - start;
                int col = local / rowsPerPage;
                int row = local % rowsPerPage;
                int x = contentLeft + col * (colWidth + 8);
                int y = top + 32 + row * MODULE_ROW_HEIGHT;
                Button button = Button.builder(moduleLabel(module), b -> {
                    module.toggle();
                    b.setMessage(moduleLabel(module));
                }).bounds(x, y, colWidth, 24).build();
                moduleButtons.add(button);
                addRenderableWidget(button);
            }

            int footerY = this.height - 36;
            addRenderableWidget(Button.builder(Component.literal("ADMIN TOOLS"),
                    b -> Minecraft.getInstance().setScreenAndShow(new dev.nexus.client.admin.AdminToolsScreen()))
                    .bounds(left, footerY, 112, 22).build());

            int navWidth = 72;
            int navX = contentLeft;
            addRenderableWidget(Button.builder(Component.literal("PREV"), b -> {
                if (page > 0) page--;
                rebuildWidgets();
            }).bounds(navX, footerY, navWidth, 22).build());
            addRenderableWidget(Button.builder(Component.literal((page + 1) + " / " + pageCount),
                    b -> {}).bounds(navX + navWidth + 4, footerY, 76, 22).build());
            addRenderableWidget(Button.builder(Component.literal("NEXT"), b -> {
                if (page + 1 < pageCount) page++;
                rebuildWidgets();
            }).bounds(navX + navWidth + 84, footerY, navWidth, 22).build());
            addRenderableWidget(Button.builder(Component.literal("CLOSE  [ESC]"), b -> onClose())
                    .bounds(left + panelWidth - 112, footerY, 112, 22).build());
        }

        private static Component moduleLabel(Module module) {
            return Component.literal((module.isEnabled() ? "●  " : "○  ") + module.name());
        }

        private static String shortName(ModuleCategory category) {
            String name = category.name();
            return name.substring(0, 1) + name.substring(1).toLowerCase();
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}

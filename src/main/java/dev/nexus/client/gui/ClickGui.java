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
        private ModuleCategory selected = ModuleCategory.MOVEMENT;
        private final List<Button> moduleButtons = new ArrayList<>();

        private ClickGuiScreen() {
            super(Component.literal("NEXUS // CLICKGUI"));
        }

        @Override
        protected void init() {
            moduleButtons.clear();
            int panelWidth = Math.min(520, this.width - 32);
            int left = (this.width - panelWidth) / 2;
            int top = Math.max(28, (this.height - 300) / 2);

            int tabWidth = Math.max(54, (panelWidth - 12) / ModuleCategory.values().length);
            int tabX = left;
            for (ModuleCategory category : ModuleCategory.values()) {
                int x = tabX;
                addRenderableWidget(Button.builder(
                        Component.literal(category == selected ? "[" + shortName(category) + "]" : shortName(category)),
                        button -> {
                            selected = category;
                            rebuildWidgets();
                        }).bounds(x, top, tabWidth - 2, 22).build());
                tabX += tabWidth;
            }

            int colWidth = (panelWidth - 12) / 2;
            int row = 0;
            int col = 0;
            for (Module module : NexusClient.modules().inCategory(selected)) {
                int x = left + col * (colWidth + 12);
                int y = top + 34 + row * 30;
                Button button = Button.builder(moduleLabel(module), b -> {
                    module.toggle();
                    b.setMessage(moduleLabel(module));
                }).bounds(x, y, colWidth, 24).build();
                moduleButtons.add(button);
                addRenderableWidget(button);
                col++;
                if (col == 2) {
                    col = 0;
                    row++;
                }
            }

            addRenderableWidget(Button.builder(Component.literal("ADMIN TOOLS  [O]"),
                    b -> Minecraft.getInstance().setScreenAndShow(new dev.nexus.client.admin.AdminToolsScreen()))
                    .bounds(left, this.height - 38, 150, 22).build());
            addRenderableWidget(Button.builder(Component.literal("CLOSE  [ESC]"),
                    b -> onClose()).bounds(left + panelWidth - 110, this.height - 38, 110, 22).build());
        }

        private static Component moduleLabel(Module module) {
            return Component.literal((module.isEnabled() ? "●  " : "○  ") + module.name());
        }

        private static String shortName(ModuleCategory category) {
            String name = category.name();
            return name.substring(0, 1) + name.substring(1).toLowerCase();
        }

        @Override
        public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float delta) {
            this.renderTransparentBackground(graphics);
            int panelWidth = Math.min(520, this.width - 32);
            int left = (this.width - panelWidth) / 2;
            int top = Math.max(28, (this.height - 300) / 2);
            graphics.drawString(this.font, "N E X U S", left, top - 18, 0xFFFFC857);
            graphics.drawString(this.font, selected.name() + " MODULES", left, top + 62, 0xFFE6E6E6);
            super.render(graphics, mouseX, mouseY, delta);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}

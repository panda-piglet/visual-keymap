package dev.xef2.visualkeymap.gui.screen;

import com.google.gson.JsonParseException;
import com.mojang.blaze3d.platform.InputConstants;
import dev.xef2.visualkeymap.KeymapSnapshot;
import dev.xef2.visualkeymap.ModConfig;
import dev.xef2.visualkeymap.VisualKeymap;
import dev.xef2.visualkeymap.api.KeyBinding;
import dev.xef2.visualkeymap.api.VisualKeymapApi;
import dev.xef2.visualkeymap.gui.NativeFileDialog;
import dev.xef2.visualkeymap.gui.widget.KeybindsListWidget;
import dev.xef2.visualkeymap.gui.widget.KeyboardWidget;
import dev.xef2.visualkeymap.input.MinecraftInputCode;
import dev.xef2.visualkeymap.mixin.HeaderAndFooterLayoutAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class VisualKeymapScreen extends OptionsSubScreen {
    private static final Logger LOGGER = LoggerFactory.getLogger(VisualKeymapScreen.class);

    private List<? extends KeyBinding> keyBindings = List.of();
    private final SharedData sharedData = new SharedData();
    private final List<InputConstants.Key> pressedKeys = new ArrayList<>();

    private KeyboardWidget keyboardWidget;
    private KeybindsListWidget keybindsListWidget;
    private boolean suppressNextRemovalSave;

    public VisualKeymapScreen(Screen parent, Options options) {
        super(parent, options, VisualKeymap.getTranslatedComponent("gui.keymap_title"));
    }

    @Override
    protected void addTitle() {
        LinearLayout header = this.layout.addToHeader(LinearLayout.vertical().spacing(4));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(this.title, this.font));
        EditBox searchBox = header.addChild(new EditBox(this.font, 200, 15, Component.empty()));
        searchBox.setHint(VisualKeymap.getTranslatedComponent("gui.search_hint").withStyle(EditBox.SEARCH_HINT_STYLE));
        searchBox.setResponder(searchText -> {
            this.sharedData.searchText = searchText;
            this.keybindsListWidget.createEntries();
        });
        this.layout.setHeaderHeight((int) (12.0 + 9.0 + 15.0));
    }

    @Override
    protected void addContents() {
        this.keyBindings = VisualKeymap.getKeyBindings();

        this.keyboardWidget = this.layout.addToContents(new KeyboardWidget(
                0, 0, 0, 0,
                ModConfig.getInstance().showNumpad, sharedData,
                this::getBindingsForKey, this::setSelectedKey
        ), LayoutSettings::alignVerticallyTop);
        this.keybindsListWidget = this.layout.addToContents(new KeybindsListWidget(
                this.minecraft, 0, 0, 0, sharedData,
                k -> {
                    k.resetToDefault();
                    this.keyboardWidget.updateKeyBindings();
                }
        ), LayoutSettings::alignVerticallyBottom);
        this.keybindsListWidget.setKeyBindings(this.getUnboundBindings());
    }

    @Override
    protected void addOptions() {
    }

    @Override
    protected void addFooter() {
        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(4));
        footer.addChild(Button.builder(VisualKeymap.getTranslatedComponent("gui.export"),
                _ -> this.doExport()
        ).width(75).build());
        footer.addChild(Button.builder(VisualKeymap.getTranslatedComponent("gui.import"),
                _ -> this.doImport()
        ).width(75).build());
        footer.addChild(Button.builder(VisualKeymap.getTranslatedComponent("gui.open_config"),
                _ -> this.minecraft.setScreenAndShow(
                        new ConfigScreen(new VisualKeymapScreen(this.lastScreen, this.options), this.options))
        ).width(75).build());
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, _ -> this.onClose()).width(75).build());
    }

    private void doExport() {
        Path defaultPath = FabricLoader.getInstance().getConfigDir().resolve("visualkeymap-export.json");
        NativeFileDialog.showSave(
                VisualKeymap.getTranslatedComponent("gui.export_dialog").getString(),
                defaultPath,
                path -> {
                    try {
                        VisualKeymap.exportKeyBindings(path.toFile());
                    } catch (IOException ignored) {
                    }
                }
        );
    }

    private void doImport() {
        NativeFileDialog.showOpen(
                VisualKeymap.getTranslatedComponent("gui.import_dialog").getString(),
                path -> {
                    try {
                        List<KeymapSnapshot.ImportMatch> matches = prepareImport(
                                path, VisualKeymap.getApiImplementations()
                        );
                        if (!matches.isEmpty()) {
                            this.minecraft.setScreenAndShow(new ImportPreviewScreen(this, matches));
                        }
                    } catch (IOException exception) {
                        LOGGER.error("Failed to read an imported keymap snapshot", exception);
                        this.showImportError("gui.import_error_io");
                    } catch (JsonParseException exception) {
                        LOGGER.error("Failed to parse an imported keymap snapshot", exception);
                        this.showImportError("gui.import_error_invalid");
                    }
                }
        );
    }

    static List<KeymapSnapshot.ImportMatch> prepareImport(Path path, List<VisualKeymapApi<?>> apis)
            throws IOException {
        return VisualKeymap.importKeyBindings(path.toFile())
                .matchBindings(apis)
                .stream()
                .filter(match -> !match.binding.getKeyCodes().equals(match.entry.keys()))
                .toList();
    }

    private void showImportError(String messageKey) {
        Runnable returnToKeymap = () -> this.minecraft.setScreenAndShow(this);
        AlertScreen errorScreen = createImportErrorScreen(
                returnToKeymap,
                VisualKeymap.getTranslatedComponent("gui.import_error_title"),
                VisualKeymap.getTranslatedComponent(messageKey)
        );
        this.suppressNextRemovalSave = true;
        this.minecraft.setScreenAndShow(errorScreen);
    }

    private static AlertScreen createImportErrorScreen(Runnable closeAction, Component title, Component message) {
        return new ImportErrorScreen(closeAction, title, message);
    }

    private static final class ImportErrorScreen extends AlertScreen {
        private static final int TITLE_Y = 16;
        private static final int MESSAGE_Y = 32;
        private static final int LINE_HEIGHT = 9;

        private final Runnable closeAction;
        private final Component message;
        private MultiLineLabel compactMessage = MultiLineLabel.EMPTY;
        private Button backButton;

        private ImportErrorScreen(Runnable closeAction, Component title, Component message) {
            super(closeAction, title, message);
            this.closeAction = closeAction;
            this.message = message;
        }

        @Override
        protected void init() {
            if (!this.needsCompactLayout()) {
                super.init();
                return;
            }

            int buttonY = this.height - 24;
            int buttonWidth = Math.min(150, this.width - 10);
            int maxLines = Math.max(1, (buttonY - MESSAGE_Y) / LINE_HEIGHT);
            this.compactMessage = MultiLineLabel.create(this.font, this.width - 20, maxLines, this.message);
            this.backButton = this.addRenderableWidget(Button.builder(CommonComponents.GUI_BACK, _ -> this.onClose())
                    .bounds((this.width - buttonWidth) / 2, buttonY, buttonWidth, 20).build());
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor graphics) {
            if (!this.needsCompactLayout()) {
                super.extractRenderState(graphics);
                return;
            }

            this.backButton.extractRenderState(graphics);
            graphics.centeredText(this.font, this.title, this.width / 2, TITLE_Y, -1);
            this.compactMessage.visitLines(TextAlignment.CENTER, this.width / 2, MESSAGE_Y,
                    LINE_HEIGHT, graphics.textRenderer());
        }

        private boolean needsCompactLayout() {
            // AlertScreen uses these bounds for its button; 26.4's Math.clamp rejects inverted bounds.
            return this.height / 6 + 96 > this.height - 24;
        }

        @Override
        public void onClose() {
            this.closeAction.run();
        }
    }

    private boolean consumeRemovalSave() {
        if (this.suppressNextRemovalSave) {
            this.suppressNextRemovalSave = false;
            return false;
        }
        return true;
    }

    private List<? extends KeyBinding> getUnboundBindings() {
        return this.keyBindings.stream()
                .filter(binding -> binding.getKeyCodes().isEmpty())
                .toList();
    }

    protected void refreshKeyBindings() {
        this.keyBindings = VisualKeymap.getKeyBindings();
        this.keybindsListWidget.setKeyBindings(this.getUnboundBindings());
        this.keyboardWidget.updateKeyBindings();
    }

    private List<? extends KeyBinding> getBindingsForKey(InputConstants.Key key) {
        int canonicalCode = MinecraftInputCode.requireCanonical(key);
        return this.keyBindings.stream()
                .filter(binding -> binding.getFullKeyCodes().contains(canonicalCode))
                .toList();
    }

    private void setSelectedKey(InputConstants.Key key) {
        int keyCode = MinecraftInputCode.requireCanonical(key);
        if (this.sharedData.selectedKeyCode != null && this.sharedData.selectedKeyCode == keyCode) {
            this.sharedData.selectedKeyCode = null;
            this.keybindsListWidget.setKeyBindings(this.getUnboundBindings());
        } else {
            this.sharedData.selectedKeyCode = keyCode;
            this.keybindsListWidget.setKeyBindings(this.getBindingsForKey(key));
        }
        this.sharedData.selectedKeyBinding = null;
    }

    @Override
    protected void repositionElements() {
        int contentHeight = this.layout.getContentHeight();
        int keyboardPadding = 5;

        ((HeaderAndFooterLayoutAccessor) this.layout).getContentsFrame().setMinHeight(contentHeight);
        this.keyboardWidget.setSize(this.width - keyboardPadding * 2, contentHeight / 2);
        this.keybindsListWidget.updateSizeAndPosition(
                this.width, contentHeight / 2 - keyboardPadding, this.layout.getHeaderHeight() + contentHeight / 2 + keyboardPadding);
        super.repositionElements();
    }

    private void setKeyBinding(boolean ended) {
        this.sharedData.selectedKeyBinding.setBoundKeys(this.pressedKeys);
        if (ended || this.pressedKeys.size() == this.sharedData.selectedKeyBinding.getMaxBoundKeys()) {
            this.sharedData.selectedKeyBinding = null;
            this.pressedKeys.clear();
        }
        this.keyboardWidget.updateKeyBindings();
        this.keybindsListWidget.updateAllEntries();
    }

    @Override
    public boolean mouseClicked(@NotNull MouseButtonEvent mouseButtonEvent, boolean bl) {
        if (this.sharedData.selectedKeyBinding != null) {
            InputConstants.Key key = InputConstants.Type.MOUSE.getOrCreate(mouseButtonEvent.button());
            if (MinecraftInputCode.encode(key).isEmpty()) {
                return true;
            }
            this.pressedKeys.add(key);
            this.setKeyBinding(true);
            return true;
        } else {
            return super.mouseClicked(mouseButtonEvent, bl);
        }
    }

    @Override
    public boolean keyPressed(@NotNull KeyEvent keyEvent) {
        InputConstants.Key key = InputConstants.getKey(keyEvent);
        if (this.sharedData.selectedKeyBinding != null && !this.pressedKeys.contains(key)) {
            if (!keyEvent.isEscape()) {
                if (MinecraftInputCode.encode(key).isEmpty()) {
                    return true;
                }
                this.pressedKeys.add(key);
            }
            this.setKeyBinding(keyEvent.isEscape());
            return true;
        } else {
            return super.keyPressed(keyEvent);
        }
    }

    @Override
    public boolean keyReleased(@NotNull KeyEvent keyEvent) {
        if (this.sharedData.selectedKeyBinding != null) {
            this.setKeyBinding(true);
            return true;
        } else {
            return super.keyReleased(keyEvent);
        }
    }

    @Override
    public void removed() {
        if (this.consumeRemovalSave()) {
            VisualKeymap.saveKeyBindings();
        }
        super.removed();
    }

    public static class SharedData {
        public String searchText = "";
        public Integer selectedKeyCode = null;
        public KeyBinding selectedKeyBinding = null;
    }
}

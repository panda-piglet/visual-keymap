package dev.xef2.visualkeymap.coresmoke;

import com.google.gson.JsonParseException;
import com.mojang.blaze3d.platform.InputConstants;
import dev.xef2.visualkeymap.KeymapSnapshot;
import dev.xef2.visualkeymap.ModConfig;
import dev.xef2.visualkeymap.VisualKeymap;
import dev.xef2.visualkeymap.api.KeyBinding;
import dev.xef2.visualkeymap.api.VisualKeymapApi;
import dev.xef2.visualkeymap.gui.screen.ImportPreviewScreen;
import dev.xef2.visualkeymap.gui.screen.VisualKeymapScreen;
import dev.xef2.visualkeymap.gui.widget.KeybindsListWidget;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.InputType;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.lwjgl.sdl.SDLVideo;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

public final class CoreProductionSmoke implements ClientModInitializer {
    private static final KeyEvent SELECT = new KeyEvent(40, 13, 0, false);
    private static final KeyEvent ESCAPE = new KeyEvent(41, 27, 0, false);
    private final FabricLoader loader = FabricLoader.getInstance();
    private final String profile = System.getProperty("visualkeymap.core.profile", "P1");
    private final boolean smallWindow = Boolean.getBoolean("visualkeymap.core.smallWindow");
    private final boolean restart = Boolean.getBoolean("visualkeymap.core.restart");
    private final List<String> evidence = new ArrayList<>();
    private final List<Step> stages = new ArrayList<>();
    private int stage;
    private int ticks;
    private boolean started;
    private boolean finished;
    private ControlsScreen controls;
    private VisualKeymapScreen keymap;
    private Screen resizingAlert;
    private CoreProvider provider;
    private List<KeymapSnapshot.ImportMatch> matches;
    private int failedWrites;
    private int failedSaves;

    @Override
    public void onInitializeClient() {
        if (Boolean.getBoolean("visualkeymap.core.manual")) {
            return;
        }
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            this.stages.add(this::verifyOrigin);
            if (this.restart) {
                this.stages.add(this::verifyRestart);
            } else {
                this.stages.add(this::openControls);
                this.stages.add(this::openFromControls);
                this.stages.add(this::queueShortcut);
                this.stages.add(this::verifyShortcut);
                if (this.smallWindow) {
                    this.stages.add(this::requestSmallWindow);
                    this.stages.add(this::verifySmallWindow);
                } else {
                    this.stages.add(this::switchNavigationMode);
                    this.stages.add(this::verifyHoverAndClickConsumption);
                }
                this.stages.add(this::openInvalidAlert);
                this.stages.add(this::closeAlertAndRetry);
                if (this.smallWindow) {
                    this.stages.add(this::expandOpenAlert);
                    this.stages.add(this::shrinkOpenAlert);
                    this.stages.add(this::closeResizedAlert);
                }
                if (this.profile.equals("P6")) {
                    this.stages.add(this::verifyExternalEditAndOpenPreview);
                    this.stages.add(this::verifyPreviewSelection);
                }
                this.stages.add(this::saveAndVerifySnapshot);
            }
            this.started = true;
        });

        // Space the stages out so screens have time to enter the real render loop.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!this.started || this.finished || client.gui.overlay() != null || ++this.ticks % 8 != 0) {
                return;
            }
            try {
                if (this.stage < this.stages.size()) {
                    this.stages.get(this.stage).run(client);
                    this.stage++;
                } else {
                    this.finish(client, null);
                }
            } catch (Throwable failure) {
                this.finish(client, failure);
            }
        });
    }

    private void verifyOrigin(Minecraft client) throws Exception {
        Path jar = Path.of(System.getProperty("visualkeymap.core.jar")).toRealPath();
        var origins = this.loader.getModContainer("visual-keymap").orElseThrow().getOrigin().getPaths();
        check(origins.size() == 1 && Files.isSameFile(jar, origins.getFirst()), "Unexpected mod origin: " + origins);
        for (String mod : List.of("malilib", "tweakeroo", "commandkeys", "modmenu")) {
            check(!this.loader.isModLoaded(mod), "Optional dependency loaded: " + mod);
        }

        List<VisualKeymapApi<?>> providers = VisualKeymap.getApiImplementations();
        List<String> names = providers.stream().map(p -> p.getClass().getSimpleName()).toList();
        if (this.profile.equals("P6")) {
            check(names.equals(List.of("MinecraftImpl", "CoreProvider")), "Unexpected providers: " + names);
            check(this.loader.getEntrypointContainers("visualkeymap", VisualKeymapApi.class).size() == 2,
                    "Missing valid or failing entrypoint");
            this.provider = (CoreProvider) providers.getLast();
        } else {
            check(names.equals(List.of("MinecraftImpl")), "Unexpected providers: " + names);
        }
        List<? extends KeyBinding> bindings = VisualKeymap.getKeyBindings();
        check(bindings.stream().anyMatch(b -> b.getId().equals("key.repeatRecipeOrTrade")), "New Minecraft binding absent");
        check(bindings.stream().anyMatch(b -> !b.getModifierKeyCodes().isEmpty()), "Debug modifier absent");
        this.evidence.add("game=" + this.loader.getModContainer("minecraft").orElseThrow().getMetadata().getVersion());
        this.evidence.add("gameDir=" + this.loader.getGameDir());
        this.evidence.add("jar=" + jar);
        this.evidence.add("sha256=" + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(jar))));
        this.evidence.add("providers=" + names + ", optional=[], bindings=" + bindings.size());
        this.evidence.add("mixins.keyMappingAccessor=used");
    }

    private void openControls(Minecraft client) {
        this.controls = new ControlsScreen(client.gui.screen(), client.options);
        client.setScreenAndShow(this.controls);
        button(this.controls, Component.translatable("options.mouse_settings"));
        button(this.controls, Component.translatable("controls.keybinds"));
        check(widgets(this.controls).filter(w -> w instanceof Button b
                && b.getMessage().equals(VisualKeymap.getTranslatedComponent("gui.open_keymap"))).count() == 1,
                "Expected one injected Controls button");
        this.evidence.add("mixins.controlsRedirect=used");
    }

    private void openFromControls(Minecraft client) {
        button(this.controls, VisualKeymap.getTranslatedComponent("gui.open_keymap")).onPress(SELECT);
        check(client.gui.screen() instanceof VisualKeymapScreen, "Controls button did not open the keymap");
        this.keymap = (VisualKeymapScreen) client.gui.screen();
        this.keymap.onClose();
        check(client.gui.screen() == this.controls, "Keymap did not return to Controls");
        this.evidence.add("mixins.headerAndFooterAccessor=used");
    }

    private void queueShortcut(Minecraft client) {
        KeyMapping shortcut = Stream.of(client.options.keyMappings)
                .filter(mapping -> mapping.getName().equals("visualkeymap.key.open_keymap")).findFirst().orElseThrow();
        check(shortcut.getDefaultKey().equals(InputConstants.UNKNOWN), "Open shortcut default should be unbound");
        shortcut.setKey(InputConstants.UNKNOWN);
        KeyMapping.resetMapping();
        KeyMapping.click(InputConstants.UNKNOWN);
        check(!shortcut.consumeClick(), "UNKNOWN generated a shortcut click");
        var key = InputConstants.getKey("key.keyboard.j");
        shortcut.setKey(key);
        KeyMapping.resetMapping();
        KeyMapping.click(key);
    }

    private void verifyShortcut(Minecraft client) {
        check(client.gui.screen() instanceof VisualKeymapScreen, "Fabric tick did not consume the shortcut");
        this.keymap = (VisualKeymapScreen) client.gui.screen();
        this.evidence.add("entrypoint.controlsAndRegisteredShortcut=pass");
    }

    private void switchNavigationMode(Minecraft client) {
        var window = client.getWindow();
        client.keyboardHandler.keyPress(window.handle(), 1, new KeyEvent(43, 9, 0, false));
        check(client.getLastInputType() == InputType.KEYBOARD_TAB && this.keymap.getFocused() != null,
                "Tab did not move focus in keyboard navigation mode");
        Button done = button(this.keymap, CommonComponents.GUI_DONE);
        double wx = (done.getX() + done.getWidth() / 2.0) * window.getScreenWidth() / window.getGuiScaledWidth();
        double wy = (done.getY() + done.getHeight() / 2.0) * window.getScreenHeight() / window.getGuiScaledHeight();
        client.mouseHandler.onMove(window.handle(), wx + 40, wy, 0, 0);
        client.mouseHandler.onMove(window.handle(), wx, wy, -40, 0);
        check(client.getLastInputType().isMouse(), "Mouse motion did not restore mouse mode");
    }

    private void verifyHoverAndClickConsumption(Minecraft client) {
        Button done = button(this.keymap, CommonComponents.GUI_DONE);
        var window = client.getWindow();
        check(done.isHovered(), "Done did not enter hover after the render loop, input=" + client.getLastInputType()
                + ", mouse=" + client.mouseHandler.getScaledXPos(window) + "," + client.mouseHandler.getScaledYPos(window)
                + ", button=" + done.getRectangle());
        var event = new MouseButtonEvent(done.getX() + done.getWidth() / 2.0, done.getY() + done.getHeight() / 2.0,
                new MouseButtonInfo(3, 0));
        check(!this.keymap.mouseClicked(event, false) && client.gui.screen() == this.keymap,
                "The Done button consumed a right-click");
        this.evidence.add("input.keyboardFocus.mouseMode.hover.rightClick=pass");
    }

    private void requestSmallWindow(Minecraft client) {
        client.options.forceUnicodeFont().set(true);
        check(SDLVideo.SDL_SetWindowSize(client.getWindow().handle(), 320, 240), "SDL rejected 320x240");
    }

    private void verifySmallWindow(Minecraft client) {
        var window = client.getWindow();
        this.evidence.add("smallWindow.framebuffer=" + window.getWidth() + "x" + window.getHeight()
                + ", scaled=" + window.getGuiScaledWidth() + "x" + window.getGuiScaledHeight());
        check(window.getGuiScaledHeight() < 144, "Window did not reach the clamp boundary");
    }

    private void openInvalidAlert(Minecraft client) throws Exception {
        List<List<Integer>> before = keyCodes();
        this.failedWrites = this.externalWrites();
        this.failedSaves = this.externalSaves();
        Method prepare = VisualKeymapScreen.class.getDeclaredMethod("prepareImport", Path.class, List.class);
        prepare.setAccessible(true);
        for (Path bad : List.of(Path.of(System.getProperty("visualkeymap.core.invalidFixture")),
                Files.writeString(this.loader.getGameDir().resolve("missing-bindings.json"), "{\"version\":1}"))) {
            try {
                prepare.invoke(null, bad, VisualKeymap.getApiImplementations());
                throw new AssertionError("Invalid snapshot accepted: " + bad);
            } catch (InvocationTargetException expected) {
                check(expected.getCause() instanceof JsonParseException, "Unexpected import failure: " + expected.getCause());
            }
        }
        this.showImportError();
        check(client.gui.screen().getTitle().equals(VisualKeymap.getTranslatedComponent("gui.import_error_title")),
                "Unexpected alert title");
        check(before.equals(keyCodes()) && this.externalWrites() == this.failedWrites
                && this.externalSaves() == this.failedSaves, "Failed import changed or saved bindings");
        this.evidence.add("bug01.invalid.rejectedWithoutWritesOrSave=true");
    }

    private void closeAlertAndRetry(Minecraft client) throws Exception {
        check(client.gui.screen().keyPressed(ESCAPE), "Escape was not handled by the alert");
        check(client.gui.screen() == this.keymap, "Alert did not return to the keymap");
        this.showImportError();
        button(client.gui.screen(), CommonComponents.GUI_BACK).onPress(SELECT);
        check(client.gui.screen() == this.keymap, "Alert Back button did not return to the keymap");
        check(this.externalWrites() == this.failedWrites && this.externalSaves() == this.failedSaves, "Alert close wrote or saved");
        Path legacy = Path.of(System.getProperty("visualkeymap.core.fixtures"), "snapshots", "legacy-v1.json");
        KeymapSnapshot snapshot = VisualKeymap.importKeyBindings(legacy.toFile());
        check(snapshot.version() == 1 && snapshot.bindings().stream().anyMatch(e -> e.keys().equals(List.of(314))),
                "Legacy fixture or tombstone is missing");
        this.evidence.add("bug01.alertEscAndBackAndImmediateLegacyRead=pass");
    }

    private void showImportError() throws Exception {
        Method showError = VisualKeymapScreen.class.getDeclaredMethod("showImportError", String.class);
        showError.setAccessible(true);
        showError.invoke(this.keymap, "gui.import_error_invalid");
    }

    private void expandOpenAlert(Minecraft client) throws Exception {
        this.showImportError();
        this.resizingAlert = client.gui.screen();
        check(SDLVideo.SDL_SetWindowSize(client.getWindow().handle(), 640, 480), "SDL rejected 640x480");
    }

    private void shrinkOpenAlert(Minecraft client) {
        check(client.gui.screen() == this.resizingAlert && client.getWindow().getGuiScaledHeight() >= 144,
                "Alert did not survive expansion");
        check(SDLVideo.SDL_SetWindowSize(client.getWindow().handle(), 320, 240), "SDL rejected resize back to 320x240");
    }

    private void closeResizedAlert(Minecraft client) {
        check(client.gui.screen() == this.resizingAlert && client.getWindow().getGuiScaledHeight() < 143,
                "Alert did not survive return to compact size");
        button(this.resizingAlert, CommonComponents.GUI_BACK).onPress(SELECT);
        check(client.gui.screen() == this.keymap, "Resized alert did not return to keymap");
        this.evidence.add("smallWindow.alert.resizeBothDirections=pass");
    }

    private void verifyExternalEditAndOpenPreview(Minecraft client) throws Exception {
        Method selectKey = VisualKeymapScreen.class.getDeclaredMethod("setSelectedKey", InputConstants.Key.class);
        selectKey.setAccessible(true);
        selectKey.invoke(this.keymap, InputConstants.getKey("key.keyboard.b"));
        EditBox search = widgets(this.keymap).filter(EditBox.class::isInstance).map(EditBox.class::cast).findFirst().orElseThrow();
        search.setValue("P6 Alpha");
        var list = widgets(this.keymap).filter(KeybindsListWidget.class::isInstance).map(KeybindsListWidget.class::cast)
                .findFirst().orElseThrow();
        var row = list.children().getFirst();
        check(row.children().getFirst() instanceof StringWidget label && label.getMessage().getString().contains("P6 Alpha"),
                "Search did not order the matching binding first");
        check(KeyBinding.getConflictBindings(VisualKeymap.getKeyBindings()).stream()
                .anyMatch(group -> group.contains(this.provider.one) && group.contains(this.provider.two)),
                "Expected same-chord conflict");
        Button edit = (Button) row.children().get(1);
        Button reset = (Button) row.children().get(2);
        edit.onPress(SELECT);
        this.keymap.keyPressed(new KeyEvent(0, 0, 0, false));
        check(this.provider.one.getKeyCodes().equals(List.of(66)), "UNKNOWN changed a live binding");
        this.keymap.keyPressed(new KeyEvent(4, 97, 0, false));
        this.keymap.keyPressed(new KeyEvent(4, 97, 0, true));
        check(this.provider.one.getKeyCodes().equals(List.of(65)), "Repeat produced a duplicate key");
        this.keymap.keyPressed(new KeyEvent(6, 99, 0, false));
        this.keymap.keyReleased(new KeyEvent(4, 97, 0, false));
        check(this.provider.one.getKeyCodes().equals(List.of(65, 67)), "Chord order changed");
        reset.onPress(SELECT);
        check(this.provider.one.isDefault(), "Row reset did not restore the default");
        edit.onPress(SELECT);
        this.keymap.keyPressed(ESCAPE);
        check(this.provider.one.getKeyCodes().isEmpty(), "Escape did not clear the binding");
        reset.onPress(SELECT);

        var a = new KeymapSnapshot.BindingEntry("core-smoke", "duplicate", List.of(65), List.of(341));
        var b = new KeymapSnapshot.BindingEntry("core-smoke", "duplicate", List.of(67), List.of(341));
        this.matches = new KeymapSnapshot(1, List.of(a, b)).matchBindings(VisualKeymap.getApiImplementations());
        check(this.matches.size() == 4 && this.matches.stream().noneMatch(m -> m.selected), "Duplicate matches were preselected");
        client.setScreenAndShow(new ImportPreviewScreen(this.keymap, this.matches));
        this.evidence.add("search.conflict.chord.repeat.unknown.clear.reset=pass");
    }

    private void verifyPreviewSelection(Minecraft client) throws ReflectiveOperationException {
        var screen = client.gui.screen();
        check(screen instanceof ImportPreviewScreen, "Expected import preview");
        this.selectPreviewRow(screen, 0);
        check(this.matches.get(0).selected, "First candidate not selected");
        this.selectPreviewRow(screen, 1);
        check(!this.matches.get(0).selected && this.matches.get(1).selected, "Same saved entry was assigned twice");
        this.selectPreviewRow(screen, 2);
        check(this.matches.get(1).selected && this.matches.get(2).selected, "Distinct one-to-one pair was rejected");
        int before = this.externalWrites();
        button(screen, VisualKeymap.getTranslatedComponent("gui.import_confirm")).onPress(SELECT);
        check(client.gui.screen() == this.keymap && this.externalWrites() == before + 2, "Preview did not apply exactly two edits");
        check(this.provider.one.getFullKeyCodes().equals(List.of(341, 67))
                && this.provider.two.getFullKeyCodes().equals(List.of(341, 65)), "Preview applied wrong provider mapping");
        this.evidence.add("bug02.duplicate.preview.exclusiveSelection.apply.existingModifier=pass");
    }

    private void selectPreviewRow(Screen screen, int index) throws ReflectiveOperationException {
        var rows = widgets(screen).filter(AbstractSelectionList.class::isInstance).map(AbstractSelectionList.class::cast)
                .findFirst().orElseThrow().children();
        var row = (ContainerEventHandler) rows.get(index);
        var nameWidget = row.getClass().getDeclaredField("nameWidget");
        nameWidget.setAccessible(true);
        var label = (StringWidget) nameWidget.get(row);
        check(label.getMessage().getString().contains(VisualKeymap.getTranslatedComponent("gui.import_ambiguous_marker").getString()),
                "Ambiguity marker missing");
        row.children().stream().filter(Checkbox.class::isInstance).map(Checkbox.class::cast).findFirst().orElseThrow().onPress(SELECT);
    }

    private void saveAndVerifySnapshot(Minecraft client) throws Exception {
        client.options.keyRepeatRecipeOrTrade.setKey(InputConstants.getKey("key.keyboard.t"));
        KeyMapping.resetMapping();
        ModConfig.getInstance().showNumpad = false;
        ModConfig.getInstance().save();
        client.options.save();
        Path exported = this.loader.getGameDir().resolve("core-export.json");
        VisualKeymap.exportKeyBindings(exported.toFile());
        KeymapSnapshot read = VisualKeymap.importKeyBindings(exported.toFile());
        check(read.version() == 1 && read.bindings().stream()
                .anyMatch(e -> e.id().equals("key.repeatRecipeOrTrade") && e.keys().equals(List.of(84))),
                "Vanilla edit missing in exported V1 snapshot");
        this.evidence.add("snapshot.export.read.configSave=pass");
    }

    private void verifyRestart(Minecraft client) {
        check(!ModConfig.getInstance().showNumpad, "Mod config did not survive restart");
        check(client.options.keyRepeatRecipeOrTrade.matches(new KeyEvent(23, 116, 0, false)),
                "Minecraft key edit did not survive restart");
        this.evidence.add("config.numpad.and.key.repeatRecipeOrTrade=retainedAfterRestart");
    }

    private static List<List<Integer>> keyCodes() {
        return VisualKeymap.getKeyBindings().stream().map(KeyBinding::getKeyCodes).map(List::copyOf).toList();
    }

    private int externalWrites() {
        return this.provider == null ? 0 : this.provider.one.writes + this.provider.two.writes;
    }

    private int externalSaves() {
        return this.provider == null ? 0 : this.provider.saves;
    }

    private void finish(Minecraft client, Throwable failure) {
        this.finished = true;
        this.evidence.addFirst("status=" + (failure == null ? "PASS" : "FAIL") + ", profile=" + this.profile
                + ", restart=" + this.restart + ", smallWindow=" + this.smallWindow + ", stagesCompleted=" + this.stage);
        if (failure != null) {
            StringWriter stack = new StringWriter();
            failure.printStackTrace(new PrintWriter(stack));
            this.evidence.add(stack.toString());
        }
        String suffix = this.restart ? "-restart" : this.smallWindow ? "-small-window" : "";
        try {
            Files.write(this.loader.getGameDir().resolve("core-production-smoke" + suffix + ".txt"), this.evidence);
        } catch (Exception error) {
            throw new IllegalStateException("Could not write core regression evidence", error);
        } finally {
            client.stop();
        }
    }

    private static Stream<GuiEventListener> widgets(ContainerEventHandler root) {
        return root.children().stream().flatMap(child -> child instanceof ContainerEventHandler container
                ? Stream.concat(Stream.of(child), widgets(container)) : Stream.of(child));
    }

    private static Button button(ContainerEventHandler screen, Component label) {
        return widgets(screen).filter(Button.class::isInstance).map(Button.class::cast)
                .filter(candidate -> candidate.getMessage().equals(label)).findFirst()
                .orElseThrow(() -> new AssertionError("Missing button " + label));
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    @FunctionalInterface
    private interface Step {
        void run(Minecraft client) throws Exception;
    }
}

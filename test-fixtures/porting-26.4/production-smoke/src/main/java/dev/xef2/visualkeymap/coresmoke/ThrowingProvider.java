package dev.xef2.visualkeymap.coresmoke;

import dev.xef2.visualkeymap.api.KeyBinding;
import dev.xef2.visualkeymap.api.VisualKeymapApi;

import java.util.List;

public final class ThrowingProvider implements VisualKeymapApi<KeyBinding> {
    public ThrowingProvider() {
        throw new IllegalStateException("Intentional P6 entrypoint failure");
    }

    @Override
    public List<KeyBinding> getKeyBindings() {
        return List.of();
    }

    @Override
    public void save() {
    }
}

package dev.xef2.visualkeymap.coresmoke;

import com.mojang.blaze3d.platform.InputConstants;
import dev.xef2.visualkeymap.api.KeyBinding;
import dev.xef2.visualkeymap.api.VisualKeymapApi;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class CoreProvider implements VisualKeymapApi<CoreProvider.Binding> {
    final Binding one = new Binding("P6 Alpha");
    final Binding two = new Binding("P6 Beta");
    int saves;

    @Override
    public List<Binding> getKeyBindings() {
        return List.of(this.one, this.two);
    }

    @Override
    public String getProviderName() {
        return "core-smoke";
    }

    @Override
    public void save() {
        this.saves++;
    }

    static final class Binding extends KeyBinding {
        private List<Integer> keys = List.of(66);
        int writes;

        Binding(String label) {
            super(Component.literal("P6 Provider"), Component.literal(label), 2);
        }

        @Override
        public String getId() {
            return "duplicate";
        }

        @Override
        public List<Integer> getKeyCodes() {
            return this.keys;
        }

        @Override
        public List<Integer> getModifierKeyCodes() {
            return List.of(341);
        }

        @Override
        public void setBoundKeys(List<InputConstants.Key> keys) {
            this.keys = keys.stream().map(key -> switch (key.getName()) {
                case "key.keyboard.a" -> 65;
                case "key.keyboard.b" -> 66;
                case "key.keyboard.c" -> 67;
                case "key.keyboard.d" -> 68;
                default -> throw new IllegalArgumentException(key.getName());
            }).toList();
            this.writes++;
        }

        @Override
        public boolean isDefault() {
            return this.keys.equals(List.of(66));
        }

        @Override
        public void resetToDefault() {
            this.keys = List.of(66);
            this.writes++;
        }
    }
}

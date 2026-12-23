# Visual Keymap — Community-maintained Fork

English | [简体中文](docs/README.zh-CN.md)

> **Unofficial community fork.** Visual Keymap was created by [XeF2](https://github.com/USTC-XeF2). This repository maintains community ports for Minecraft. This branch targets **Minecraft 26.4 and 26.4.1**. Upstream project information remains available from the [original repository](https://github.com/USTC-XeF2/visual-keymap).

## Download

**Minecraft 26.4 / 26.4.1 Fabric:** [Community Beta 1](https://github.com/panda-piglet/visual-keymap/releases/tag/v1.4.1-26.4-community-beta.1). The existing download also supports the 26.4.1 core client.

This build is a **GitHub Pre-release** with limited compatibility coverage. For Minecraft 26.3, see the [26.3 Community Beta 1](https://github.com/panda-piglet/visual-keymap/releases/tag/v1.4.1-26.3-community-beta.1).

![Screenshot of Visual Keymap Screen](docs/screenshot.png)

## What Visual Keymap does

Visual Keymap displays currently bound keys on a visual keyboard layout and lets players edit bindings from Minecraft and supported mods in one configuration screen.

- Open it from `Options → Controls → Visual Keymap`.
- View, search, edit, clear and reset supported bindings in a unified interface.
- Import and export version 1 snapshots.

## Requirements and installation

Required:

- Minecraft 26.4 or 26.4.1 final release
- Fabric
- Java 25
- Fabric Loader 0.20.1 or a newer compatible release
- Fabric API for the installed Minecraft version (tested with `0.169.2+26.4` on 26.4 and `0.170.1+26.4.1` on 26.4.1)

Install Fabric Loader and Fabric API, then place `visual-keymap-26.4-1.4.1-community-beta.1.jar` in the client's `mods` directory.

The maintainer tested the core workflow, import/export and a real hotkey scenario with a Xaero map mod. Runtime validation of the MaLiLib/Tweakeroo, CommandKeys and Mod Menu integrations, the combined optional-provider setup, and macOS-specific input remains pending. This beta runs without the optional integrations. [Compatibility details](docs/porting-26.4/COMPATIBILITY.md)

The 26.4.1 validation covers the published JAR, core features and the external Provider API. The maintainer's earlier manual and Xaero tests were performed on 26.4. [26.4.1 compatibility report (Chinese)](docs/porting-26.4/26.4.1-COMPATIBILITY-REPORT.md)

## Community edition changes

- Ported the core client and GUI to Minecraft 26.4 and preserved the Provider API, canonical keycodes, and version 1 snapshots.
- Fixed the import error screen at small GUI sizes when Force Unicode Font is enabled.
- Carried forward the invalid-snapshot handling and one-to-one resolution of ambiguous bindings.

Important compatibility notes:

- Old version 1 snapshots cannot uniquely identify bindings from different mods when they share the same provider and binding ID. The import preview marks these entries as ambiguous and may require the user to select the intended target.
- CommandKeys macros are intentionally excluded from Visual Keymap snapshot exports, matching the original behavior.
- Rare physical keys, additional mouse buttons and macOS-specific input have limited hardware coverage.

See the [Community Beta release notes](https://github.com/panda-piglet/visual-keymap/releases/tag/v1.4.1-26.4-community-beta.1) and [26.4 known issues](docs/porting-26.4/COMPATIBILITY.md). Report community-edition problems on the [fork issue tracker](https://github.com/panda-piglet/visual-keymap/issues).

## Developer integration

Mods with independent key binding systems can expose their bindings by registering the existing `visualkeymap` entrypoint:

```json
"entrypoints": {
  "visualkeymap": [
    "com.example.mymod.MyModVisualKeymapImpl"
  ]
}
```

The entrypoint class implements `dev.xef2.visualkeymap.api.VisualKeymapApi`. See `dev.xef2.visualkeymap.api.MinecraftImpl` for the built-in implementation and `KeyBinding` for the binding contract. The Minecraft 26.4 community port preserves this Provider API and its existing entrypoint name.

## License and credits

Visual Keymap is licensed under the GNU General Public License version 3. Original authorship and upstream project credit belong to XeF2 and the upstream contributors.

See [LICENSE](LICENSE), [NOTICE](NOTICE), and the [original Visual Keymap repository](https://github.com/USTC-XeF2/visual-keymap).

# Visual Keymap — 社区维护 Fork

[English](../README.md) | 简体中文

> **非官方社区维护 Fork。** Visual Keymap 由 [XeF2](https://github.com/USTC-XeF2) 原创。此分支维护 **Minecraft 26.4 和 26.4.1** 的社区移植版。原项目资料见[上游仓库](https://github.com/USTC-XeF2/visual-keymap)。

## 下载

**Minecraft 26.4 / 26.4.1 Fabric**　[Community Beta 1](https://github.com/panda-piglet/visual-keymap/releases/tag/v1.4.1-26.4-community-beta.1)。原下载件已通过 26.4.1 核心客户端验证。

这是兼容验证范围有限的 GitHub **Pre-release（预发布版）**。使用 Minecraft 26.3 的玩家可下载 [26.3 Community Beta 1](https://github.com/panda-piglet/visual-keymap/releases/tag/v1.4.1-26.3-community-beta.1)。

![可视化键位图界面的屏幕截图](screenshot-zh-CN.png)

## Visual Keymap 的功能

Visual Keymap 可以在可视化键盘布局中显示当前绑定的键位，并允许玩家在一个统一配置界面中编辑 Minecraft 和受支持模组的键位。

- 从`选项 → 按键控制 → 可视化键位图`打开。
- 在统一界面中查看、搜索、编辑、清空和重置受支持的键位。
- 导入和导出版本 1 快照。

## 运行要求与安装

必需：

- Minecraft 26.4 或 26.4.1 正式版
- Fabric
- Java 25
- Fabric Loader 0.20.1 或更新的兼容版本
- 适用于所用 Minecraft 版本的 Fabric API（26.4 使用 `0.169.2+26.4`，26.4.1 使用 `0.170.1+26.4.1` 完成测试）

安装 Fabric Loader 和 Fabric API，然后将 `visual-keymap-26.4-1.4.1-community-beta.1.jar` 放入客户端的 `mods` 目录。

维护者已测试核心功能、导入导出以及一个 Xaero 地图模组的真实热键场景。MaLiLib/Tweakeroo、CommandKeys、Mod Menu、全部可选 Provider 共存和 macOS 专属输入仍待验证。核心功能可独立运行。 [兼容性说明](porting-26.4/COMPATIBILITY.md)

26.4.1 已使用公开发布的 JAR 验证核心功能与外部 Provider API。此前的维护者人工回归和 Xaero 热键测试是在 26.4 上进行的。 [26.4.1 兼容性报告](porting-26.4/26.4.1-COMPATIBILITY-REPORT.md)

## 社区版改进

- 核心客户端和界面已适配到 Minecraft 26.4，保留原 Provider API、Canonical Keycode 和版本 1 快照。
- 修复强制 Unicode 下小窗口导入错误提示导致的崩溃。
- 延续非法快照的安全提示及歧义绑定的一对一选择。

重要兼容性说明：

- 当不同模组使用相同的 provider 和 binding ID 时，旧版 version 1 快照无法唯一标识目标绑定。导入预览会将这些记录标记为歧义，并可能要求用户手动选择正确目标。
- CommandKeys 宏仍不会进入 Visual Keymap 快照导出，与原版行为一致。
- 部分罕见物理键和额外鼠标按键已经过数据安全验证，但尚未在所有实体设备上测试。

详细信息请查看 [Community Beta 发布说明](https://github.com/panda-piglet/visual-keymap/releases/tag/v1.4.1-26.4-community-beta.1)和 [26.4 已知问题](porting-26.4/COMPATIBILITY.md)。社区版问题请提交到 [Fork issue tracker](https://github.com/panda-piglet/visual-keymap/issues)。

## 开发者集成

拥有独立键位绑定系统的模组可以通过注册现有的 `visualkeymap` entrypoint 暴露其键位：

```json
"entrypoints": {
  "visualkeymap": [
    "com.example.mymod.MyModVisualKeymapImpl"
  ]
}
```

入口点类需要实现 `dev.xef2.visualkeymap.api.VisualKeymapApi`。内置实现可参考 `dev.xef2.visualkeymap.api.MinecraftImpl`，键位契约可参考 `KeyBinding`。Minecraft 26.4 社区移植版保留了这一 Provider API 及原有 entrypoint 名称。

## 许可证与署名

Visual Keymap 使用 GNU General Public License version 3。原始作者及上游项目署名归 XeF2 和上游贡献者所有。

请参阅 [LICENSE](../LICENSE)、[NOTICE](../NOTICE)及[原始 Visual Keymap 仓库](https://github.com/USTC-XeF2/visual-keymap)。

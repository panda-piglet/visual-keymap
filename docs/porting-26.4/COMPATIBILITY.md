# Minecraft 26.4 Community Beta 兼容性与已知事项

本社区预发布面向 Minecraft 26.4 正式版，使用 Java 25、Fabric Loader 0.20.1 和 Fabric API 0.169.2+26.4 完成验收。原版按键、外部 Provider API、Canonical Keycode 以及版本 1 快照继续使用原有契约。维护者报告人工回归整体正常，导入导出正常，一个 Xaero 地图模组的真实热键场景正常。 [测试证据](TEST-EVIDENCE-MATRIX.md)

2026-12-23 补充确认 Minecraft 26.4.1 正式版核心兼容性，沿用同一 Community Beta 1 JAR，测试使用 Java 25、Fabric Loader 0.20.1 和 Fabric API 0.170.1+26.4.1。26.4.1 上的 P1 与 P6 已作独立生产 JAR 回归。既有人工与 Xaero 测试的证据范围仍为 26.4。 [小版本兼容性报告](26.4.1-COMPATIBILITY-REPORT.md)

## 暂缓验收

| 功能 | 当前证据与维护事项 |
| --- | --- |
| P2 · Mod Menu | 已保留适配器，候选版用于编译。待验证真实配置入口、返回和依赖缺席场景。 |
| P3 · MaLiLib / Tweakeroo | 维护者在本次评审时尚未取得 26.4 更新。MaLiLib 0.30.2 仅用于编译，未装入被验收客户端。待取得兼容版本后验证真实热键、Tweakeroo、编辑保存及真实重复 ID。 |
| P4 · CommandKeys | 已保留适配器，候选版用于编译。待验证配置文件、组合键、执行与重启持久化。 |
| P5 · 完整共存 | 待可选依赖分别通过后验证跨 Provider 冲突、顺序、联合编辑和重启。 |
| macOS 专属输入及其他缺失设备 | 无 macOS 设备可验收 Caps Lock 等专属路径。罕见键与额外鼠标按键的实体覆盖仍有限。 |

上述状态表示验收暂缓。P1 和 P6 已在不安装这些可选集成的客户端验证。Xaero 热键反馈仅覆盖这次实际使用的场景。

26.4.1 调查时，MaLiLib 0.31.1、Tweakeroo 0.31.2、CommandKeys 3.106.0+26.4.1 与 Mod Menu 22.0.0-rc.3 已提供声明支持 26.4.1 的候选版本。适配层所用二进制接口的静态检查通过，实际集成验收仍暂缓。

## 继承的版本 1 行为

- 版本 1 以 Provider 和绑定 ID 匹配。旧快照中出现重复 ID 时，预览要求显式选择目标，可消除多重匹配。
- 版本 1 保存修饰键数据。导入保留原有匹配和应用语义。
- CommandKeys 宏沿用既有排除规则，不进入快照导出。
- F25 的历史编号仍为 tombstone，未知扩展编号可作为数据保存，无法应用到 live 绑定。 [26.3 历史记录](../release/KNOWN-ISSUES.md)

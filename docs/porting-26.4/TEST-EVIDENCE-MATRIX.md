# Minecraft 26.4 发布测试证据矩阵

发布范围为 `v1.4.1-26.4-community-beta.1` 的核心功能和外部 Provider API。表中保留自动证据、维护者汇总反馈和延期项的证据边界。

| 门槛或场景 | 状态 | 证据 |
| --- | --- | --- |
| Minecraft 26.4 正式版、Java 25 | U1–U2 本地通过 | 完整 `clean test build` 与 39 项 JUnit，0 失败、错误或跳过。 [构建报告](U1-BUILD-REPORT.md) |
| P1 · 核心成品、可选依赖缺席 | 通过 | OpenGL 正常启动、Controls 和快捷键、三个实际 Mixin、重启持久化及 Unicode 小窗口。Loader origin 与 U2 成品 SHA-256 相符。 |
| P6 · 外部 API | 通过 | OpenGL 与 Vulkan 运行，核对外部入口顺序、抛异常入口隔离、无可选依赖及重复 ID 的匹配、预览、互斥选择和应用。 |
| Canonical Keycode、Snapshot V1 和 API | 通过 | 编码表、匹配实现、历史样本与原测试断言保留。9 个 API 相关类的公开或受保护描述符与 26.3 发布件相同。 |
| BUG-01 | 自动回归通过 | 历史非法文件拒绝、错误提示、失败时零外部写入与保存、关闭及立即读取有效历史文件。 |
| BUG-02 | 模型及 P6 通过 | 外部 Provider 的重复 ID 场景通过。MaLiLib 的实际重复 ID 验收归入 P3/P5。 |
| 人工回归总体 | 维护者报告正常 | 维护者确认使用 U2 成品 JAR。未提供逐项结果或额外日志。 |
| 人工导入、导出 | 维护者报告正常 | 仅记录导入、导出功能正常。 |
| Xaero 地图热键 | 维护者报告正常 | 真实第三方热键场景。具体 Xaero 产品、版本和操作明细未提供。 |
| 人工测试对象 | 已确认 | `visual-keymap-26.4-1.4.1-community-beta.1.jar`，SHA-256 `c1993df3a6a2600bcbd7036c53949ab31ac6ace8af54c22c7c9695315073514e`。用于与 U4 候选 JAR 逐条目比对。 |
| P2 · Mod Menu | 暂缓 | 可编译候选版可用，运行时验收待做。 |
| P3 · MaLiLib / Tweakeroo | 暂缓 | 维护者尚未取得 MaLiLib 26.4 更新。维护者估计需要一至两周，实际可用日期待上游确认。 |
| P4 · CommandKeys | 暂缓 | 可编译候选版可用，运行时验收待做。 |
| P5 · 可选 Provider 共存 | 暂缓 | 依赖 P2–P4 独立验收。 |
| macOS 专属输入及其他缺少设备的路径 | 暂缓 | 维护者未进行 macOS 专属测试。其他硬件用例没有新增逐项确认。 |

自动回归记录详见 [U2](U2-REGRESSION-REPORT.md)。GitHub CI、Release Preflight、候选 JAR 与人工测试对象的核对以及公开资产验证由 U4 发布报告记录。

Minecraft 26.4.1 的后续验证单独记录于 [26.4.1 兼容性报告](26.4.1-COMPATIBILITY-REPORT.md)，以上各行保留 26.4 原始验收范围。

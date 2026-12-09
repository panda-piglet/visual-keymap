# Minecraft 26.4 迁移差异审查

## 构建与元数据

`build.gradle` 将 Loom 从 1.19.3 升到 1.19.7。复现和源码依据见 [构建报告](U1-BUILD-REPORT.md)。`gradle.properties` 更新 Minecraft、Fabric API 和两个第三方编译坐标。MaLiLib 的 26.3 JAR 继续提供编译期接口。三项集成都由成品在运行时按原有入口和存在性机制发现。旧项目中的 C1/C2/C3 专项启动定义依旧存在，它们的第三方运行条件留待 U3。新的 P1/P6 专用夹具在独立 Gradle 项目中显式接收成品 JAR。

`fabric.mod.json` 使用 Gradle 展开的 `~${minecraft_version}`，成品为 `~26.4`。Fabric Loader、Java、Gradle、Fabric API 坐标、三项 Mixin 及可选入口由构建或成品直接核验。

## GUI 调用差异

| 文件 | 修改点 | 审查证据 |
| --- | --- | --- |
| `KeyboardWidget.java` | `extractContents(GuiGraphicsExtractor)` | 保留键帽边框、填充、文字及原有方法体。 |
| `KeybindsListWidget.java` | `extractContent(GuiGraphicsExtractor, boolean)` 与 3 次子组件绘制 | 保留 Reset、Edit、名称的绘制顺序、坐标更新和 tooltip。 |
| `ImportPreviewScreen.java` | 同一列表回调与 3 次子组件绘制 | 保留复选框、名称、键位变化的绘制顺序、选中与可叙述项。 |
| `VisualKeymapScreen.java` | 导入错误提示在原版钳位上下界反转时使用紧凑布局 | 正常尺寸调用原版 `AlertScreen.init/extractRenderState`。紧凑布局保留原有标题、提示正文、Back 按钮、Esc 与旁白消息，按可用高度布置正文及按钮。 |

小窗口属于 U2 实际发现的生产问题。Windows 的 SDL 最小窗口为 320×240。强制 Unicode 会把尺度 1 提为 2，实测 GUI 为 160×120。原版提示在 `height / 6 + 96 > height - 24` 时进入无效的 `Math.clamp`。120 高度的日志为 `IllegalArgumentException: 116 > 96`。选择在 Visual Keymap 提示内部处理同一尺寸条件，使报警已显示时也经得起扩展或缩小；错误分类、失败后禁止保存、返回和重试仍经过既有路径。 [U2 证据与实测结果](U2-REGRESSION-REPORT.md)

## 兼容性不变量

- 比较 26.3 正式发布件和最终 JAR 的 `javap -protected -s` 输出，`api` 下的类型与 `VisualKeymap`、`KeymapSnapshot` 相关公开、受保护描述符在 9 个被检查类中一致。渲染重写是 Minecraft GUI 的内部扩展点。
- `CanonicalInputCode`、`MinecraftInputCode`、历史编码表和 SHA 校验依旧采用基线文件。V1 数据格式、键码归一化与匹配代码均为基线实现。原 39 项测试源码和断言保留。
- `VisualKeymap` 仍按 Minecraft → 外部入口 → MaLiLib → CommandKeys 注册。P6 断言实际顺序 [MinecraftImpl, CoreProvider]，并确认抛异常的另一个入口没有注册成功。带全部可选 Provider 的顺序现场验证留待 P5。
- Controls 重定向及两个 Accessor 的实现与声明均为基线文件。P1/P6 用成品入口和界面初始化路径调用三个 Mixin。
- 当前差异未改变输入处理。UNKNOWN、自动重复及组合键的客户端脚本证据见 [U2](U2-REGRESSION-REPORT.md)，系统布局和实体设备验收见 [人工清单](MANUAL-REGRESSION-CHECKLIST.md)。

## 测试与发布范围

`test-fixtures/porting-26.4/production-smoke/` 是新增夹具，执行时用 Loader 的 mod origin 以及 JAR SHA-256 核对被测文件。它使用历史 BUG-01 非法文件与 V1 legacy fixture，并在 P6 用外部 Provider 执行 BUG-02。原 26.3 夹具、历史文档、CI 工作流以及 Release Preflight 配置保留。后续发布前须更新 Preflight 内的 26.3 期望，并审核 U3 的可选依赖和 U4 的发布范围。

# U2 核心回归测试报告

**结论**　26.4 核心自动回归通过。U2 成品在 P1、P6、P1 重启和强制 Unicode 小窗口场景通过。U4 阶段已收到维护者的人工回归汇总。可选集成和 macOS 专属输入继续暂缓。

## U4 维护者人工反馈

- 维护者确认人工回归整体功能正常，导入和导出正常，使用 Xaero 地图模组的真实第三方热键场景测试正常。
- 维护者确认人工回归和 Xaero 测试使用了下文的 U2 成品 JAR，SHA-256 为 `c1993df3a6a2600bcbd7036c53949ab31ac6ace8af54c22c7c9695315073514e`。
- MaLiLib 尚未更新。一至两周是维护者估计。其他第三方集成尚未验证，Xaero 反馈只对应其实际热键场景。缺少设备，未测试 macOS 专属输入。
- 上述记录为汇总反馈，未提供逐项断言、截图或日志。更细项目沿用既有自动证据与覆盖范围。 [发布测试证据矩阵](TEST-EVIDENCE-MATRIX.md)

## 成品与隔离环境

- 使用 Windows 上的 Minecraft 26.4 正式版、Java 25、Fabric Loader 0.20.1 和 Fabric API 0.169.2+26.4。日志确认 OpenGL 3.3.0 与 Vulkan 1.4.341 均使用 NVIDIA 610.88 驱动。SDL 日志为 `SDL-3.4.14-62f10da`。
- 生产 JAR 为工作区的 `.tmp/porting-26.4/build/libs/visual-keymap-26.4-1.4.1-community-beta.1.jar`，SHA-256 为 `c1993df3a6a2600bcbd7036c53949ab31ac6ace8af54c22c7c9695315073514e`。每次探针都以 Loader 的实际 mod origin 对照成品路径，并记录同一哈希。
- [独立 Gradle 夹具](../../test-fixtures/porting-26.4/production-smoke) 的编译和运行均接收上述 JAR，游戏目录为夹具的 `runs/` 子目录。自动测试使用 Fabric 的测试账号和空白隔离实例配置，重启场景专门复用相同的 P1 目录。正常游玩的实例没有被用于测试。
- P1 的实际 Provider 列表是 `[MinecraftImpl]`，枚举 64 条。P6 是 `[MinecraftImpl, CoreProvider]`，枚举 66 条（含两条外部绑定）。P6 另有一个故意抛异常的外部入口，正常 Provider 仍成功注册。MaLiLib、Tweakeroo、CommandKeys 和 Mod Menu 在五次运行中均缺席。

## 分层记录

| 层级 | 已取得的证据 |
| --- | --- |
| 静态检查 | 原版 `AlertScreen` 的钳位条件和 Window 缩放关系已核对，三个 Mixin 与 26.3 的声明无差异。实际成品与已发布 26.3 JAR 比较 9 个 API 相关类的 `javap -protected -s` 输出一致。 |
| 编译与打包 | `clean test build` 通过。元数据、包内容、原 39 项测试及 SHA-256 见 [U1 报告](U1-BUILD-REPORT.md)。另执行 `dependencies --configuration runtimeClasspath`，输出没有四个可选运行时 mod 坐标。 |
| 单元测试 | 39/39 通过，0 失败、0 错误、0 跳过。保留 BUG-01、BUG-02、归一化表、版本 1 匹配和历史文件的原有断言。 |
| 客户端启动 | 五次独立运行均越过启动遮罩并产生当次 PASS 文件。日志无 `InvalidMixin`、`InjectionError`、`NoClassDefFoundError` 或 `LinkageError`。测试账号的 Realms/Signaling 401 与 Windows 性能计数器警告出现后，正常继续到探针和退出。 |
| 实际功能 | 在正在运行的正式客户端内调用界面按钮、键盘和鼠标处理器，观察真实 render loop 的 hover，检查预览选择、成品导入导出及磁盘持久化。具体边界见下文。 |
| 人工验收证据 | 维护者已反馈整体功能、导入导出和 Xaero 热键正常。实体输入、原生对话框取消、键盘布局、旁白和其他视觉细节缺少逐项结果。macOS 项目因缺设备未执行。 [维护者清单](MANUAL-REGRESSION-CHECKLIST.md) |
| 因依赖暂缓 | P2/P4 的 Mod Menu 与 CommandKeys 候选版运行时验证，P3 的 MaLiLib/Tweakeroo，以及需要所有三项集成的完整 P5。 |

## 成品运行矩阵

Gradle 退出码 0 与夹具记录的当次 `status=PASS` 同时成立。所有日志位于工作区 `.tmp/porting-26.4/`。下表 PASS 文件相对于 [夹具目录](../../test-fixtures/porting-26.4/production-smoke)。

| 组合 | 渲染后端 | 证据 | 已执行的功能 |
| --- | --- | --- | --- |
| P1 | OpenGL | `u2-verified-p1-opengl.log`，`runs/p1-opengl/core-production-smoke.txt`，10 阶段 | 三个 Mixin、Controls 与快捷键入口、UNKNOWN、Tab 焦点转移、鼠标模式、实际渲染后的 Hover 和右键不消费、V1 读写、BUG-01 及配置保存。 |
| P1 重启 | OpenGL | `u2-verified-p1-opengl-restart.log`，`runs/p1-opengl/core-production-smoke-restart.txt`，2 阶段 | 关停后重启，数字区设置和原版 `key.repeatRecipeOrTrade` 的 T 键仍有效。 |
| P6 | Vulkan | `u2-verified-p6-vulkan.log`，`runs/p6-vulkan/core-production-smoke.txt`，12 阶段 | P1 的公共步骤，外部 API、失败入口隔离、搜索命中排序、同组合冲突、模拟重复与按序双键编辑、解绑、Reset、BUG-02 歧义预览和实际应用。 |
| P6 | OpenGL | `u2-verified-p6-opengl.log`，`runs/p6-opengl/core-production-smoke.txt`，12 阶段 | 同一套 P6 成品验证并检查 OpenGL 路径。 |
| P1 最小窗口 | OpenGL | `u2-verified-p1-opengl-small.log`，`runs/p1-opengl-small/core-production-smoke-small-window.txt`，13 阶段 | 实际 SDL 窗口及强制 Unicode 下打开错误提示，Esc、Back 和双向缩放路径均可返回。 |

输入探针用真实 `KeyboardHandler.keyPress` 发送 Tab。鼠标坐标通过真实 `MouseHandler.onMove` 送入客户端，并等待下一段渲染循环检查 Done 按钮的 Hover。快捷键通过已注册 `KeyMapping` 的点击队列驱动。P6 使用合成 `KeyEvent` 验证 A、重复 A、C、释放 A 的调用序列，独立检查 UNKNOWN、Esc 清空与 Reset。真实游戏键盘布局切换、其他释放顺序和设备按键仍在人工表。

对于原版新增键位，成品实际枚举出 `key.repeatRecipeOrTrade`，并检查至少一项带原版调试修饰键的绑定。P1 改写新增原版键位，V1 导出包含 canonical T（84），随后重新读取并在重启时确认生效。分类视觉、提示细节和全部语言/缩放组合留待人工检查。

## 历史 Bug 与小窗口

- **BUG-01**　历史非法样本及缺少 `bindings` 的样本，在成品的 `prepareImport` 路径抛出预期的 `JsonParseException`。客户端显示预期本地化标题，Esc 和 Back 均返回原界面，随后能立即读取历史 V1 样本及 F25 tombstone。P6 计数和活跃键位比较确认失败与提示切换过程中零外部写入、零保存。此探针直接调用导入准备和提示路径，原生文件选择、取消及其回调链另行人工执行。
- **BUG-02**　P6 的真外部入口创建两个相同 ID 的 live 绑定。两条历史格式的 V1 条目形成 4 个候选，全部默认未选。检查实际预览行的歧义标签与复选框，选择同一条目的第二候选会撤销第一候选，随后只应用两个互不冲突的匹配。现有修饰键得到保留。MaLiLib 集成尚待验收。
- **小窗口实测**　通过 SDL 将独立窗口调整为物理 320×240 并开启强制 Unicode，实测 GUI 为 160×120。修复前 `AlertScreen.init` 的 `Math.clamp` 抛出 `IllegalArgumentException: 116 > 96`。修复后在 160×120 开启和关闭提示均通过。保持提示打开时扩大物理窗口到 640×480，再回到 320×240，提示仍可关闭并回到同一界面。修复仅针对错误提示在无效范围内的布局，正常尺寸沿用原版路径。 [失败记录](../../../.tmp/porting-26.4/u2-small-window-failure.txt)
- **探针修正**　试跑发现两个探针时序/定位问题。启动遮罩存在时界面不会接收真实渲染提取，因此 Hover 步骤等待遮罩消失。预览的歧义标签是绘制组件，`children()` 只公开复选框，因此探针从实际行读取标签。两处均为夹具修正，最终矩阵通过同样的功能断言。

## 实际执行命令

在仓库根目录执行。首次运行先通过 [U1 命令](U1-BUILD-REPORT.md#实际命令与构建产物) 准备依赖和资源。以下命令的日志以 `u2-verified-*` 保存。

```powershell
$env:GRADLE_USER_HOME = (Resolve-Path ../.gradle-user-home).Path
$jar = (Resolve-Path ../.tmp/porting-26.4/build/libs/visual-keymap-26.4-1.4.1-community-beta.1.jar).Path
$smoke = 'test-fixtures/porting-26.4/production-smoke'
$flags = @('runClient','--offline','--no-daemon','--no-problems-report','--console=plain','--max-workers=4')
.\gradlew.bat -p $smoke "-PcoreJar=$jar" -PcoreProfile=P1 -PcoreBackend=opengl -PcoreSmallWindow=false @flags
.\gradlew.bat -p $smoke "-PcoreJar=$jar" -PcoreProfile=P1 -PcoreBackend=opengl -PcoreRestart=true @flags
.\gradlew.bat -p $smoke "-PcoreJar=$jar" -PcoreProfile=P6 -PcoreBackend=vulkan -PcoreSmallWindow=false @flags
.\gradlew.bat -p $smoke "-PcoreJar=$jar" -PcoreProfile=P6 -PcoreBackend=opengl -PcoreSmallWindow=false @flags
.\gradlew.bat -p $smoke "-PcoreJar=$jar" -PcoreProfile=P1 -PcoreBackend=opengl -PcoreSmallWindow=true @flags
.\gradlew.bat --init-script ../.tmp/porting-26.4/u1-isolated-build.init.gradle dependencies --configuration runtimeClasspath --offline --no-daemon --no-problems-report --console=plain
```

## 后续审查

维护者批准以有限兼容范围先行发布。可选运行时范围和 macOS 继续按 [26.4 发布验收清单](RELEASE-CHECKLIST.md) 跟踪。

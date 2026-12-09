# U1 构建迁移报告

**结论**　通过。Minecraft 26.4 正式版、Java 25 和 Gradle 9.8.2 的完整构建及 39 项 JUnit 通过。实际采用 Loom 1.19.7，原因见下文。

## 基线与构建环境

- 在 `port/mc-26.3` 的 `fc655831224dbd8149c327076196dd752fa5a189` 创建本地 `port/mc-26.4`。26.3 发布 Tag 解引用为 `0469e705623ae022893951255f92bb152f4c9dfc`。工作区已有的 `U0-MIGRATION-INVESTIGATION.md` 和 `docs/bugfixes/EVIDENCE-INVENTORY.md` 已保留。
- 使用 GraalVM JDK `25.0.4+7.1`、Gradle wrapper `9.8.2`、Fabric Loader `0.20.1`、Fabric API `0.169.2+26.4`。构建输出位于工作区父层的 `.tmp/porting-26.4/build`，已有 26.3 产物及测试报告仍可读取。
- 生产 JAR 沿用 `1.4.1-community-beta.1` 的 mod 版本号，文件名和 Mod 元数据均标识 Minecraft 26.4。该 JAR 用于本地验证。

## U0 结论差异与处理

原定 Loom 1.19.3 在 Gradle 配置阶段退出。26.4 官方清单包含 `org.lwjgl:lwjgl:3.4.3-mojang`。Loom 的 `LibraryContext.supportsJava19OrLater` 对点分字段调用 `Integer.parseInt`，日志为 `NumberFormatException: For input string: "3-mojang"`。U0 的独立 `javac` 直接使用已取得的 JAR，未经过 Loom 的库处理器。

检查官方源码包后确认 1.19.4、1.19.5 和 1.19.6 保留同一解析实现。1.19.7 先去掉版本后缀再解析数值，且发布模块仍要求 Gradle 插件 API 9.8.0 和 Java 25。本次据此只升级 Loom。1.19.7 实际通过配置与构建，并用原版选定的 Mojang LWJGL/SDL 启动客户端。 [Loom 1.19.3](https://maven.fabricmc.net/net/fabricmc/fabric-loom/1.19.3/)、[Loom 1.19.7](https://maven.fabricmc.net/net/fabricmc/fabric-loom/1.19.7/)、[Mojang 26.4 清单](https://piston-meta.mojang.com/v1/packages/f28593f100192e4ff35c66734d29aad86fc7afd8/26.4.json)

## 修改与依赖范围

| 文件 | 迁移内容 |
| --- | --- |
| `gradle.properties`、`build.gradle`、`src/main/resources/fabric.mod.json` | 切换游戏和 Fabric API，采用 Loom 1.19.7，根据游戏版本扩展 `~26.4`，并为开发启动指定版本化的隔离运行目录。 |
| `KeyboardWidget.java`、`KeybindsListWidget.java`、`ImportPreviewScreen.java` | 适配 3 处渲染重写和 6 处子组件调用。布局计算、组件绘制顺序、颜色及原有交互沿用基线逻辑。 |
| 可选依赖 | MaLiLib 0.30.2 仅用于编译。CommandKeys 使用 Fabric beta `TMB3Hf2Z`，Mod Menu 使用 `22.0.0-beta.2`，均仅用于编译。开发运行时默认不拉入这三个候选或 26.3 Tweakeroo。生产客户端探针逐一断言四个 mod ID 缺席。 |

U2 根据小窗口的复现证据给 `VisualKeymapScreen.java` 增加了紧凑错误提示。下面记录最终重建的成品，修复前的构建日志单独保留。

## 实际命令与构建产物

在仓库根目录运行。隔离 init 脚本将根项目的 `layout.buildDirectory` 设为 `project.file('../.tmp/porting-26.4/build')`。

本次脚本内容如下，路径相对于仓库根目录。

```groovy
gradle.beforeProject { project ->
    if (project == project.rootProject) {
        project.layout.buildDirectory.set(project.file('../.tmp/porting-26.4/build'))
    }
}
```

```powershell
$env:GRADLE_USER_HOME = (Resolve-Path ../.gradle-user-home).Path
$init = (Resolve-Path ../.tmp/porting-26.4/u1-isolated-build.init.gradle).Path
.\gradlew.bat --init-script $init clean test build --no-daemon --no-problems-report --stacktrace --console=plain
.\gradlew.bat --init-script $init clean test build --offline --no-daemon --no-problems-report --stacktrace --console=plain
```

| 证据 | 结果 |
| --- | --- |
| `u1-gradle.log` | Loom 1.19.3 配置失败，堆栈定位到 `LibraryContext`。 |
| `u1-gradle-loom-1.19.7.log` | `BUILD SUCCESSFUL in 1m 8s`。 |
| `u2-final-build.log` | 小窗口修复后的完整重建 `BUILD SUCCESSFUL in 11s`，9 项 Gradle 任务执行。 |
| `u2-final-artifact-audit.txt` | 7 个 JUnit XML 共 39 项通过，0 失败、0 错误、0 跳过。`fabric.mod.json` 为仅客户端、Minecraft `~26.4`、Loader `>=0.20.1`。三个 Mixin 均在产物中。 |
| 成品 | `../.tmp/porting-26.4/build/libs/visual-keymap-26.4-1.4.1-community-beta.1.jar`，122,093 字节。 |
| 最终 SHA-256 | `c1993df3a6a2600bcbd7036c53949ab31ac6ace8af54c22c7c9695315073514e`。 |

ZIP 共 70 条目，含许可证与 NOTICE，两者字节与仓库文件相同。扫描无嵌套 JAR、可选第三方类、测试探针类。旧 26.3 已发布下载件重新核对为 `CCFB834361257FF580D13A3510ED20EAEEA08B2070BA50D84534280B0BC46A67`。依赖运行范围与验证分类见 [U2 回归报告](U2-REGRESSION-REPORT.md)。

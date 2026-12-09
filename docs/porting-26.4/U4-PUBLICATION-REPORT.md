# U4 发布报告 · Visual Keymap 26.4 Community Beta 1

**状态**　2026 年 12 月 9 日 13:17:09（北京时间）已公开发布为 GitHub Pre-release。

## 发布身份与下载

| 项目 | 结果 |
| --- | --- |
| Minecraft / Mod 版本 | 26.4 正式版 / `1.4.1-community-beta.1` |
| Git Commit | `c938a448be8f3fa346c1d29450eb7a5152134dd5` |
| Git Tag | `v1.4.1-26.4-community-beta.1`，注释 Tag 对象 `6717493279c351005964e9201becad199d611150`，解引用到上述 Commit |
| 远程分支 | [port/mc-26.4](https://github.com/panda-piglet/visual-keymap/tree/port/mc-26.4) |
| GitHub Release | [Visual Keymap 1.4.1 for Minecraft 26.4 — Community Beta 1](https://github.com/panda-piglet/visual-keymap/releases/tag/v1.4.1-26.4-community-beta.1)，ID `474716333`，`draft=false`，`prerelease=true`，`isLatest=false` |
| 生产 JAR | [visual-keymap-26.4-1.4.1-community-beta.1.jar](https://github.com/panda-piglet/visual-keymap/releases/download/v1.4.1-26.4-community-beta.1/visual-keymap-26.4-1.4.1-community-beta.1.jar)，121,899 字节 |
| SHA-256 | `67d75198889d97df1f576b974e4e0eaf0f4e85266922a7231ab3afd294693fbf`。 [SHA256SUMS.txt](https://github.com/panda-piglet/visual-keymap/releases/download/v1.4.1-26.4-community-beta.1/SHA256SUMS.txt) |

Tag 延续 26.3 的命名规则，Minecraft 版本写入 Tag 和 JAR 文件名。26.3 远程分支仍指向 `fc655831224dbd8149c327076196dd752fa5a189`，Tag 对象仍为 `d4b9e9c1edc0fef10aee8f79a0235e9a2fa79ed2`，原预发布保留。 [26.3 Community Beta 1](https://github.com/panda-piglet/visual-keymap/releases/tag/v1.4.1-26.3-community-beta.1)

## 发布前工程审查

- 对照 26.3 已发布 Tag 和 U0–U2 报告，生产变更集中在 26.4 依赖与元数据、三个 GUI 渲染签名及其六个子组件调用，以及小窗口导入错误提示。U4 自 U2 起的构建输入差异仅为 `NOTICE`，更新目标版本和社区改动说明。 [迁移差异审查](MIGRATION-DIFF-REVIEW.md)
- Canonical Keycode 的表与实现、Snapshot V1 格式与匹配语义、对外 API、三个现有 Mixin 和 Provider 顺序沿用 U2 的验证结果。对照 26.3 发布件的 9 个 API 相关类公开或受保护描述符一致。
- 审查候选 Git 树差异，未发现反编译源码、个人游戏配置、敏感文件、本机绝对路径或临时游戏目录。26.3 历史文档、测试源码与夹具保留。原有两份未跟踪文件保留在本地，未进入候选提交。
- JAR 内 `fabric.mod.json` 为仅客户端，Minecraft 约束为 `~26.4`，要求 Fabric Loader `>=0.20.1` 和 Fabric API。三个 Mixin 均为必需客户端 Mixin，配置为 `JAVA_25`。LICENSE 与 NOTICE 匹配构建检出的文件。生产包扫描无嵌套 JAR、第三方依赖类或探针类。

## CI、Preflight 与成品复验

| 门槛 | 结果 |
| --- | --- |
| GitHub CI | 同一候选 Commit，Ubuntu 构建成功。 [运行 #48233960016](https://github.com/panda-piglet/visual-keymap/actions/runs/48233960016) |
| GitHub Release Preflight | 同一 Commit，`READY`。Temurin 25.0.5.1、Gradle 9.8.2、Loom 1.19.7。7 个 JUnit XML，共 39 项通过，0 失败、0 错误、0 跳过。上传的是本报告所列 SHA-256 的成品。 [运行 #48233978661](https://github.com/panda-piglet/visual-keymap/actions/runs/48233978661) |
| 本地复现 | 同一候选 Commit 在 Windows 的隔离目录执行 `clean test build` 和 Preflight，通过。Windows JAR SHA-256 为 `e803d684e315b8353ca1bb7ffd4724edd7974d766bb170146bbcbb1dc35468a8`。公开资产采用通过远程 Preflight 的 Linux JAR。 |
| 远程产物实际运行 | 将远程 Preflight 的同一 JAR 作为 Fabric mod 加载。P1 OpenGL、P1 重启、P6 Vulkan、P6 OpenGL、P1 强制 Unicode 小窗口共五次通过。每个探针记录相同 SHA-256 和实际 mod origin，四个可选 mod 均缺席。 |
| 人工测试可追溯性 | 维护者确认使用 U2 成品进行人工回归及 Xaero 地图热键测试。U2 的 SHA-256 为 `c1993df3a6a2600bcbd7036c53949ab31ac6ace8af54c22c7c9695315073514e`。逐条目比对确认两份 JAR 的文件条目集合相同，共 54 个。46 个类文件与 `fabric.mod.json` 均逐字节一致。内容变更仅为 `META-INF/NOTICE`，另有 LICENSE、两份语言 JSON 和 Mixin 配置的 CRLF/LF 表示差异。 |

保留既有 CI 和 Release Preflight 流程。Preflight 的目标与产物名切换到 26.4，增加了候选 Commit、精确 39 项结果、成品名称、三个 Mixin、元数据和外部类隔离检查。实际命令包括 `./gradlew clean test build --no-daemon --stacktrace`、`gh workflow run release-preflight.yml --ref port/mc-26.4`、`gh run download 48233978661` 和针对下载件的 `runClient` 矩阵。证据保存在工作区 `.tmp/porting-26.4/u4/`，包括 `remote-preflight/`、`u4-exact-commit-build.log` 和 `u4-candidate-*.log`。原 U2 隔离实例和日志保留。

## 公开发布核对

在发布前重新下载草稿里的 JAR 及校验文件并通过 SHA-256 核对。公开发布后，以未登录请求验证 Release 页、JAR 和校验文件，三项均返回 HTTP 200。公开 JAR、草稿 JAR、远程 Preflight 报告和 GitHub 资产摘要的 SHA-256 一致。公开页包含中英双语说明、版本、下载链接和兼容范围。远程分支与 Tag 解引用均复核为候选 Commit。

## 兼容范围与后续事项

已确认 Minecraft 26.4 核心与外部 Provider API、可选依赖缺席、版本 1 导入导出。维护者反馈人工回归整体正常，导入和导出正常，一个 Xaero 地图模组的真实热键测试正常。此次反馈仅记录这些汇总项。 [测试证据矩阵](TEST-EVIDENCE-MATRIX.md)

P2–P5 与 macOS 专属输入暂缓。这些项目的发布资格与核心范围分别记录。MaLiLib 更新的一至两周是维护者估计。 [兼容性与已知事项](COMPATIBILITY.md)

- [ ] 取得 MaLiLib 26.4 兼容版后验证适配、组合键、保存及依赖缺席。
- [ ] 用 Tweakeroo 验证实际热键和真实重复 ID。
- [ ] 完成 CommandKeys 与 Mod Menu 的运行时集成测试。
- [ ] 分别通过后执行完整 P5，核对跨 Provider 顺序、冲突和持久化。
- [ ] 有设备时完成 macOS 专属输入及其他硬件测试。

根据后续结果和实际代码变更决定是否需要 Community Beta.2。此报告作为发布后的本地记录，Tag 和远程验收分支保持指向上表的候选 Commit。

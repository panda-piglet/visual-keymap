# Minecraft 26.4 Community Beta 发布验收清单

## 已批准范围

- [x] 采用 `v1.4.1-26.4-community-beta.1`。延续 26.3 Tag 格式，Gradle 与 JAR Mod 版本均为 `1.4.1-community-beta.1`。
- [x] 仅在 GitHub 发布 Community Beta。P2–P5、macOS 专属输入和缺设备用例延期。
- [x] 维护者报告核心人工测试、导入导出及 Xaero 地图热键正常，并确认测试对象是 U2 成品。
- [x] 从 26.3 发布 Tag 审查差异。保留历史分支、发布、测试、文档和证据。 [迁移差异](MIGRATION-DIFF-REVIEW.md)
- [x] 核查核心构建和 39 项 JUnit 的原始覆盖。P1/P6、三个 Mixin、依赖缺席、Canonical Keycode、Snapshot V1 和 API 通过 U1–U2 验证。 [证据矩阵](TEST-EVIDENCE-MATRIX.md)
- [x] 中英 README、Changelog、兼容性和已知事项更新为本次验证范围。

## 候选资格与公开核对

下列结果以 `U4-PUBLICATION-REPORT.md` 的最终记录为准。

- 同一候选 Commit 的 GitHub CI 全绿，Release Preflight 为 READY，报告包含 39 项通过和产物哈希。
- 对候选 JAR 核对文件名、SHA-256、版本、`~26.4`、客户端范围、三个 Mixin、GPLv3 LICENSE 与 NOTICE、第三方和探针隔离。
- 将候选条目与维护者确认的 U2 测试 JAR 比对。确立程序内容与配置一致性，明确归档中授权的 NOTICE 文字变更和可验证的文本换行差异。
- 用候选 JAR 实际执行 P1/P6，确保不用外部集成即可运行。发布前确认没有已知阻塞性核心问题。
- 无误后用准确 Commit 创建 Tag。建立 GitHub Pre-release，上传合格 JAR 和校验文件。重新下载公开 JAR，核对 SHA-256、版本、链接和双语兼容性说明。

## 后续维护

- [ ] MaLiLib 发布 26.4 兼容版本后复核适配层。
- [ ] 用 Tweakeroo 执行真实热键和重复 ID 测试。
- [ ] 完成 CommandKeys 集成验证。
- [ ] 完成 Mod Menu 集成验证。
- [ ] 验证完整 P5。
- [ ] 验证 macOS 专属输入。

是否需要 Community Beta.2，按补测结果及实际代码变更决定。

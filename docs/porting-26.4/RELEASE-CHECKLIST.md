# Minecraft 26.4 Community Beta 发布验收清单

## 已批准范围

- [x] 采用 `v1.4.1-26.4-community-beta.1`。延续 26.3 Tag 格式，Gradle 与 JAR Mod 版本均为 `1.4.1-community-beta.1`。
- [x] 仅在 GitHub 发布 Community Beta。P2–P5、macOS 专属输入和缺设备用例延期。
- [x] 维护者报告核心人工测试、导入导出及 Xaero 地图热键正常，并确认测试对象是 U2 成品。
- [x] 从 26.3 发布 Tag 审查差异。保留历史分支、发布、测试、文档和证据。 [迁移差异](MIGRATION-DIFF-REVIEW.md)
- [x] 核查核心构建和 39 项 JUnit 的原始覆盖。P1/P6、三个 Mixin、依赖缺席、Canonical Keycode、Snapshot V1 和 API 通过 U1–U2 验证。 [证据矩阵](TEST-EVIDENCE-MATRIX.md)
- [x] 中英 README、Changelog、兼容性和已知事项更新为本次验证范围。

## 候选资格与公开核对

最终时间、Commit、Tag、工作流及下载地址见 [U4 发布报告](U4-PUBLICATION-REPORT.md)。

- [x] 同一候选 Commit 的 GitHub CI 全绿，Release Preflight 为 READY，报告包含 39 项通过和产物哈希。
- [x] 候选 JAR 的文件名、SHA-256、版本、`~26.4`、客户端范围、三个 Mixin、GPLv3 LICENSE 与 NOTICE、第三方和探针隔离核对通过。
- [x] 与维护者确认的 U2 JAR 逐条目比对，类文件及 Mod 元数据一致，记录 NOTICE 和换行差异。
- [x] 用远程候选 JAR 通过 P1/P6、重启和小窗口复验，未发现阻塞性核心问题。
- [x] Tag 指向验收 Commit，GitHub Pre-release 已公开。重新下载公开 JAR 核对 SHA-256，并检查版本、链接和双语兼容性说明。

## 后续维护

- [ ] MaLiLib 发布 26.4 兼容版本后复核适配层。
- [ ] 用 Tweakeroo 执行真实热键和重复 ID 测试。
- [ ] 完成 CommandKeys 集成验证。
- [ ] 完成 Mod Menu 集成验证。
- [ ] 验证完整 P5。
- [ ] 验证 macOS 专属输入。

是否需要 Community Beta.2，按补测结果及实际代码变更决定。

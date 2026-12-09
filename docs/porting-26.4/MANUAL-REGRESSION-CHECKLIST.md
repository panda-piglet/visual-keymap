# 26.4 人工回归验收清单

验收以最终生产 JAR 为准，先记录其 SHA-256，再附操作系统、Minecraft 版本、Fabric Loader/API、实际日志中的渲染后端、窗口尺寸、GUI Scale 和键盘布局。只使用新的测试实例或独立游戏目录，存档和配置都从测试副本开始。P1 只装 Visual Keymap 和 Fabric API。P6 使用 [独立夹具](../../test-fixtures/porting-26.4/production-smoke) 的外部 Provider。

成品及复现命令见 [构建报告](U1-BUILD-REPORT.md) 和 [回归报告](U2-REGRESSION-REPORT.md)。每一行记录 PASS、FAIL 或暂缓，附截图、日志或复现操作。

从仓库根目录按回归报告设置 `$env:GRADLE_USER_HOME`、`$jar` 和 `$smoke`，再运行以下命令。手工模式使用独立的 `runs/p6-vulkan-manual`，启动后保留界面。用 `P1` 和 `opengl` 替换对应参数可验证其他组合。

```powershell
.\gradlew.bat -p $smoke "-PcoreJar=$jar" -PcoreProfile=P6 -PcoreBackend=vulkan -PcoreManual=true runClient --offline --no-daemon
```

P6 测试 Provider 支持 A、B、C、D 四个测试键。检查 M1–M8 时使用 P1 的原版绑定。复现重复 ID 可在隔离目录保存下面的 V1 文件，两个外部 live 绑定的初始主键都是 B。

```json
{"version":1,"bindings":[
  {"provider":"core-smoke","id":"duplicate","keys":[65],"modifiers":[341]},
  {"provider":"core-smoke","id":"duplicate","keys":[67],"modifiers":[341]}
]}
```

| 项目 | 待验收操作 | 通过条件 |
| --- | --- | --- |
| 实体键盘与组合 | 为打开快捷键分配一个普通键，在本地测试世界按一次、长按、松开。编辑 P6 双键，比较 A 后按 C、C 后按 A、先释放第一键、先释放第二键，以及一键按住产生自动重复。测试 Esc 清空和 Reset。 | 初始未绑定不会误开。活动键和顺序与操作一致，无重复键、意外触发或卡住选中状态，重置后为原默认值。 |
| 键盘布局与 macOS | 在 US 和另一实际系统布局下打开同一张键盘图，比较切换前、切换后及关闭重开。macOS 测 Caps Lock 作为按住功能与组合一员，实测按下、取消及其他修饰键。 | 物理键保持相同 canonical 身份，显示和系统布局相符。Caps Lock 可释放，组合编辑不会遗留粘连键。 |
| 实体鼠标、焦点与滚轮 | 测 M1–M5，有硬件时测 M6–M8。用 Tab、方向键、Enter 导航，从键盘焦点切回鼠标，确认按钮、键帽与列表行 hover 和 tooltip。滚动有足够条目的列表，比较普通滚轮、Shift + 滚轮与触控板横向滚动。 | 焦点、提示与光标模式对应当前设备。无效点击与有效点击消费符合所在控件预期。滚动表现可解释且不会改变键位。 |
| 展示、分类与无障碍 | P1 检查 `Repeat Recipe/Trade`，修改绑定制造冲突，切换搜索/排序选项和数字区开关。开启屏幕旁白，在键帽、列表、预览和错误提示间切换。 | 新键位归类正确，冲突和搜索排序准确，提示和旁白能区分相关控件和错误信息。 |
| 窗口、GUI Scale、渲染后端 | 分别在 OpenGL 和 Vulkan 下查看 Controls、键盘、配置、导入预览。切换 Auto 和手动 GUI Scale，调整窗口，测试最小窗口。开启强制 Unicode 后在 320×240 打开非法导入提示，并在提示显示时扩大和缩小窗口。 | 画面、焦点、文字可读性和按键定位正常。错误提示能用 Esc 或 Back 返回，缩放或变更尺寸无崩溃。 |
| SDL 对话框与 BUG-01 | 从 GUI 真实打开导入和导出对话框；分别取消、选择历史非法文件、连续选择错误类型、用 OK/Back 或 Esc 关闭、立即重试合法 V1。测试 en_us/zh_cn 和导出覆盖；记录 P6 写入和保存计数、文件哈希及重启结果。 | 取消不会弹出错误或写文件。非法文件安全报错，零 Provider 写入和保存，提示可关闭，立即重试成功。旧合法文件可加载，导出可读且覆盖符合预期。 |
| BUG-02 匹配与实际预览 | P6 制造同 Provider 同 ID 的不同 live 绑定与重复快照条目。执行前先确认未选中，尝试让同一条目或同一目标匹配多个候选。应用、取消各一次，记录写入数。 | 歧义行有标记，互斥选择正确，确认只写每个选中目标一次，取消不应用任何绑定。真实 MaLiLib 复测另排 P3/P5。 |
| 真实持久化 | 通过 GUI 更改数字区/排序和一个原版键位，Done 退出后完全关闭客户端。重启复查，再导出并与改动前版本比对。 | 改动持久保存，修改范围与操作一致，历史 V1 字段与键码含义可读。 |

历史详细方案为 [BUG-01](../bugfixes/BUG-01-MANUAL-TEST.md)、[BUG-02](../bugfixes/BUG-02-MANUAL-TEST.md) 和 [26.3 手工回归指南](../porting-26.3/MANUAL-REGRESSION-GUIDE.md)。MaLiLib/Tweakeroo、CommandKeys 与 Mod Menu 的真实联动验收归入后续 U3。

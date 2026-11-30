# T29 · 个人助手及关联展示文案更名

- 任务 ID：T29；状态见 [TASKS.md](../../TASKS.md)；更新时间：2026-11-30。
- 类型：修复展示品牌残留。目标与验收：个人助手主页面与资料弹窗三处名称、通话摘要输入中的助手称呼、复制文本的剪贴板标签均为「如意 AI」；相关测试更新且构建通过。
- 范围：仅修改 `PersonalAgentScreen.kt`、`CallSummaryGenerator.kt`、`AndroidSelfPort.kt` 和受影响的测试。暂不修改协议路径、包名、证书 CN、配对标识、类名、`MikaLogo`、存量数据或其他历史文字；不提交、不推送、不发布。
- 方案快照 v2（2026-11-30）：用户选择「连其他展示一起改」并确认「按 v2 实施」。定向替换五处展示用途字面量，更新 UI 断言和通话摘要角色断言；保留技术标识，避免历史 T10 中批量更名误改证书 CN 的回归。可实现：定向修改；暂不实现：技术标识更名（兼容风险，以保留旧标识兜底）；不可实现：无；待确认：设备端布局与剪贴板展示，由用户设备验收。
- 影响评估：不改数据库、权限、接口、文件路径、签名或网络；通话摘要提交给模型的角色称呼变化，剪贴板 label 变化但内容不变。模块影响限定为个人助手 UI、通话摘要生成、复制操作。失败时仅撤回本任务代码及测试差异，保留原技术标识；若设备显示不符，继续使用旧版安装包。
- 责任与溯源：需求及设备验收责任人为用户；修改及本地验证操作人为 AI 助手。个人助手三处原代码负责人 Ziyi Zhuang（`954c1d91`，2026-11-11）；其他文件原代码负责人按 Git blame 查证。本次实际日期 2026-11-30；Commit ID 未提交（暂无 Commit ID）。
- 原代码负责人补充：通话摘要原作者 yangzhanyu1994（`b321adf1`，2026-11-12）；剪贴板标签原作者 Cynosure（`8bd8d4be`，2026-11-11）。本次实际日期 2026-11-30；Commit ID 未提交（暂无 Commit ID）。
- S2/S3 实施与验证：个人助手主界面及两种资料弹窗布局三处 `Text("Mika")` 改为 `Text("如意 AI")`；通话摘要的 assistant 角色名称与剪贴板 label 同步更名；仪器测试断言同步，新增通话摘要单测验证角色名。`git diff --check` 通过；JDK21 执行 `:app-main:testDebugUnitTest --tests 'com.wangzan101.mika.calls.CallSummaryGeneratorTest' :app-main:compileDebugAndroidTestKotlin` 成功，日志 `/tmp/mika-t29-brand-check-20261130.log`。未运行设备仪器测试，不宣称真机效果已验。
- S4/S5 真机验收（2026-11-30）：手机 `33325df` 上原 Dev 包 `0.1.101/code101`，按用户选择将共用版本升至 `0.1.102/code102`，用 JDK21 成功构建 `:app-main:assembleDebug :app-main:assembleDebugAndroidTest -PdevInstall`（`/tmp/mika-t29-device-build-20261130.log`）。安装前拉取原 APK 与新包比对签名 SHA-256，一致后 `adb install -r` 返回 Success；安装后仍为 `com.zl.ruyiai.yuan.dev`、`0.1.102/code102`，首次安装时间未变，未卸载、未清数据。打开真实应用，通过 UI 层级实测个人助手主页面及点击头像后资料弹窗均显示「如意 AI」；另一紧凑布局未覆盖，剪贴板标签与通话摘要角色名未做设备端专项验证。仪器测试运行被 Android 37/Espresso 的 `InputManager.getInstance` 缺失阻断（`/tmp/mika-t29-device-test-20261130.log`），不是通过；早前定向单测及仪器测试编译通过。仍未提交、未推送、未发布到 beta/official；公共版本源已升至 102，后续正式发版需考虑此版本。

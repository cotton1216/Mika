# T28 原仓附件面板入口和长按预览

- 日期：2026-11-28；操作人：AI 助手；本次 Commit ID 未提交（暂无 Commit ID）。上游仅指密卡原作者 `origin=https://github.com/wangzan101/Mika`，原代码负责人 Troy Liu（上游提交 `6d3236b74bb2e6f90ba263a26a648b20a0b9d81e`，2026-11-26）；本地 `ChatAttachments.kt` 最近提交责任人 oymy（`afe3da1a`，2026-11-24）。
- S0 范围：只移植上游 #863/#864 的最近照片入口单行短文案、最近照片长按预览；保留点选/取消选中、相册选择器与现有照片权限逻辑。不合并原仓整个 17 文件提交，不引入原仓 PlusSheet 的本地不存在结构，不改其他任务、接口、数据、权限、依赖、发布或生产服务。
- S1 方案快照 v1 与偏差：本地 `ChatAttachments.kt` 中 RecentCell 改用 Compose `combinedClickable`，点按仍 onToggle，长按进入应用查看页；本地 `AttachFiles` 实际没有 `openPending`（`AttachSources.kt:40-101`），故改为后台校验 MediaStore URI 可读后直接调用本地 `FileViewer.open`，不可读提示附件失效，不改选中列表。面板右侧照片入口换短文案并强制单行、省略号，仍调用 onAlbum。复用现有 11 语言资源、增加附件仪器测试。验收定向测试、Dev APK 编译、仪器测试编译、`git diff --check`；设备端 Espresso 断言另行验证。
- 影响/风险/回滚：只影响聊天附件面板可视交互，无持久化数据或跨模块接口改变。长按可能与点击事件竞争；缩短入口文案影响本地化表达；预览对失效 URI 需安全提示。若回归只回退 T28 相关 Kotlin、资源和测试片段，保留 T19–T27 及既有未提交改动。Android 37 模拟器当前 Espresso 因 `InputManager.getInstance` 反射兼容问题在交互前失败，不能冒称通过设备验收；本轮不会为此扩大测试框架依赖改动。
- S2 实施：在主工作树按原仓指定提交适配，本地单文件入口结构与原仓不同，未 cherry-pick。实际修改 `app-main/src/main/java/com/wangzan101/mika/ui/ChatAttachments.kt`、`app-main/src/androidTest/java/com/wangzan101/mika/ui/ChatAttachmentsTest.kt` 及 `app-main/src/main/res/values*/strings_chat.xml` 中 11 种语言的 `attach_more`；未修改 `AttachSources.kt`。新增测试验证「更多」继续打开原相册和长按后选中语义保持；但测试使用不可读的假 URI，只证明选中状态不变，未证明真实图片查看页成功打开。
- S3 验证：执行代理报告 JDK21 下定向单测、`:app-main:assembleDebug -PdevInstall`、`:app-main:compileDebugAndroidTestKotlin -PdevInstall` 及 `git diff --check` 均通过，主代理已复核核心改动与 diff check。Android 37 模拟器 Espresso 在初始化输入时反射失败，因此未运行新增仪器测试；不宣称预览实机验收。若预览 URI 在打开前失效，应用内查看页仍有自身加载错误处理，需设备确认。
- S4/S5：未发布、安装、提交或推送。需重新安装包含 T28 的 Dev APK 才能实际使用；建议兼容设备手动测大字号、长按打开大图、返回选中状态及无效照片提示。任务状态以 [TASKS.md](../../TASKS.md) 的 T28 行为唯一事实源。

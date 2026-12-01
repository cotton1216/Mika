# T30 · 远程登录使用如意账号替代中继账号密码

- 类型：优化现有登录入口；操作人：AI 助手；原代码负责人：`oymy`（最近提交 `90bf1cf4efb2df6e45caa9c6fa8395e75230180f`）；日期：2026-11-30；Commit ID 未提交（暂无 Commit ID）。唯一状态源：[TASKS.md](../../TASKS.md) T30。
- S0 范围：保留远程配对码，把可见“账号密码”入口改为如意账号登录；宿主复用已有登录页和 `RemoteSso.signIn`，独立远程复用 `SignInController`。本期不删除底层 `loginWithPassword`/服务端接口，不改凭据或协议，不自动提交/推送/发布。方案经用户确认，快照见 [实施方案](../../.trae/documents/ruyi-account-login-replace-password.md)。
- S1 影响及回滚：影响仅手机端远程连接页、次级登录页和失败文案；原配对码注册不动。宿主登录回跳、独立 SSO 注册失败重试可能回归，若发生可回退此次 UI 路由和文案，不清除或迁移设备凭据。已有 T29 未提交发布记录保持原样。
- S2 实现：宿主连接页“没有配对码”直达现有如意登录；独立远程仅展示如意账号授权卡；误入宿主次级页时提供回宿主入口。注册失败时显示错误与重新授权按钮，不沿用一次性票；同步更新过时提示。底层密码 API 保留但 UI 不再调用。
- S3 验证：`./gradlew clean :lib-ruyi-remote-ui:testDebugUnitTest :app-main:assembleDebug -PdevInstall` 通过（首次在 Dex 合并时命中旧 `mcp-demo` 路径缓存，clean 后成功，日志 `/tmp/mika-ruyi-login-entry-clean-build-20261130.log`）；新增 `SignInMessageTest` 定向通过且 Dev 构建通过（`/tmp/mika-ruyi-login-entry-tests-20261130.log`）。源码链路复核：`AppNav.kt` 宿主回调转现有 `RuyiLogin`、独立端打开 `AltSignIn`，`ConnectScreen.kt` 已无密码表单、配对码仍走原入口，`SignedIn` 注册失败时显示错误及重新授权入口；`git diff --check` 通过。上述仅证明源码路径和构建，不等于点击及服务端交互验收。宿主与独立应用的真机登录回跳、配对码实际兑换、取消授权及注册失败重试尚未设备验证；不能宣称设备验收完成。
- S4/S5：未安装手机、未提交/推送/发布；下一步分别在宿主和独立应用验证登录及失败重试，再决定发布。

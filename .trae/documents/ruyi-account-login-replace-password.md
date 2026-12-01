# 如意远程登录入口调整方案

## Context
当前远程连接页保留配对码，但“没有配对码？用账号登录”进入的次级页面仍展示中继账号密码输入。用户要求将这一方式替换为**如意账号登录**，配对码仍可用；不能只换文案。Mika 宿主已有如意登录页和 `RemoteSso.signIn` 联动，独立 Remote 已有 `SignInController` 浏览器授权。方案状态：可实现；不更改中继鉴权协议或已保存的设备凭据。

## 方案快照（待批准）
- 宿主 `showSso=false`：在 `lib-ruyi-remote-ui/src/main/kotlin/com/xxt/zl/ai/ruyiremote/ui/AppNav.kt` 的 `ConnectScreen.onOpenAlternatives` 分流，直接调用 `onBackToHostSignIn`，由 `app-main/src/main/java/com/wangzan101/mika/ui/MainActivity.kt` 现有回调打开如意账号登录页；成功注册后按既有 revision 机制返回 Remote；失败仍可回到配对码，不创建第二套登录流程。
- 独立 Remote `showSso=true`：保持进入 `AlternateSignInScreen`，在 `lib-ruyi-remote-ui/src/main/kotlin/com/xxt/zl/ai/ruyiremote/ui/screen/ConnectScreen.kt` 移除 `PasswordCard`、表单与密码说明，只显示原有 `SsoCard` 及失败反馈；主入口文字明确“如意账号登录”。兼顾意外到达 `showSso=false` 二级页的返回宿主入口，避免空白页。
- 同步修订 `lib-ruyi-remote-ui/src/main/kotlin/com/xxt/zl/ai/ruyiremote/ui/RemoteSession.kt` 中 `ACCOUNT_AUTH_REQUIRED` 对“账号密码”的误导提示；保留 `loginWithPassword` 底层 API 和服务端端点，本期仅移除面向用户的密码登录入口，避免扩大兼容性变更。配对码路径不动。独立 SSO 换票成功、设备注册失败时，确保错误可见并能重新授权，不误报成功。
- 影响范围：仅手机远程模块入口/导航/失败文案；不更改主账号、设备凭据、网络协议、数据库或发布渠道。风险为宿主登录回跳、独立 SSO 重试；若回归，回退本次入口与提示变更，保留原凭据。已有未提交的 `docs/tasks/T29-personal-brand-text.md` 不覆盖。实施时遵照项目任务台账与追溯规则落档，不自动提交、推送或发布。

## 验证
- 针对宿主/独立入口与失败重试补定向测试：配对码仍可用；宿主没有密码表单且转如意登录；独立只展示 SSO；取消授权、换票失败、设备注册失败都能恢复/重试。
- 执行对应模块测试及 `:app-main:assembleDebug -PdevInstall`，核查可见文案不再引导中继密码登录；真机分别验证配对码和如意账号回跳。正式发布需另行确认。

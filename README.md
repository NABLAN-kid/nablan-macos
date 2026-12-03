# 纳布兰

NABLAN 网站的全生态控制台。同一个仓库里有两套原生应用，都对着 [www.thyself.org.cn](https://www.thyself.org.cn) 已经提供的接口办事：账号、邮筒、共创、新闻和展厅。产品、仓库、区块链、资源和志愿按官网目录登记。没有单独的账号库，也不把官网页面嵌进窗口。

显示名称都是「纳布兰」。Bundle ID / applicationId 都是 `cn.org.thyself.nablan`。

界面沿用现在官网的纸墨语言：暖纸底 `#F2EFE6`、纸面 `#ededed`、墨色 `#232323`、引言底 `#101010`、白卡片、直角，以及官网手写标志。macOS 正文用 Arial / PingFang SC，Android 用系统中文（Noto Sans SC 或设备默认字体）。

```
macos/      已有的 Xcode 工程，scheme 为 Nablan
android/    Kotlin + Jetpack Compose 手机控制台，以及可侧载的 APK
```

这台 Linux 环境不能编出已签名的 macOS `.app`。Mac 应用请在 Xcode 里打开运行。

## 在 Mac 上打开

需要 macOS 14 或更新版本，以及 Xcode 16 或更新版本。

1. 用 Xcode 打开 `macos/Nablan.xcodeproj`。
2. 选择 scheme **Nablan**。
3. 按 Run。

或在 Mac 上：

```bash
cd macos
chmod +x scripts/build-macos.sh
./scripts/build-macos.sh
open "build/DerivedData/Build/Products/Debug/纳布兰.app"
```

签名默认是本机运行。若 Xcode 要求开发团队，在 Signing & Capabilities 中选择你的团队，或保持 Sign to Run Locally。应用沙盒只申请网络客户端权限。

`macos/preview/` 是控制台窗口的浏览器稿，用来在没有 Mac 时看版面。它不加载官网页面。说明见 `macos/README.md`。

## 在 Android 手机上安装

安装包已经放在仓库里：

`android/dist/nablan-1.0.0.apk`

SHA-256：`c8e81ea7618ba9c63071a32c6c7edecebcaedf3984012ec01392cf0be1b7d7c1`

这是用仓库里的侧载密钥签过名的 release 包，可以直接安装。它不是 Google Play 上架包。最低系统是 Android 8.0（API 26），适配常见的 arm64 和 armeabi-v7a 手机。

安装：

1. 用手机浏览器打开本仓库中的 `android/dist/nablan-1.0.0.apk`（若发布了 GitHub Release，也可以从 Release 下载同一个文件）。
2. 下载 APK。
3. 如果系统提示禁止安装，到系统设置中允许当前浏览器或文件管理器「安装未知应用」。不同品牌的菜单位置不同，常见是「设置 → 安全」或「设置 → 应用 → 特殊应用权限 → 安装未知应用」。
4. 打开刚下载的 APK，确认应用名为「纳布兰」后安装。
5. 回到桌面打开「纳布兰」。

## 重新编译 Android

需要 JDK 17 或更新版本，以及 Android SDK（compileSdk 35，build-tools 35 或 34）。在 `android/local.properties` 写一行 `sdk.dir=/你的/Android/sdk`，或设置环境变量 `ANDROID_HOME`。`local.properties` 不要提交。

```bash
cd android
./gradlew :core:test :app:assembleRelease
```

产物在 `android/app/build/outputs/apk/release/app-release.apk`。debug 和 release 都用同一把侧载密钥签名：

| 项 | 值 |
| --- | --- |
| 文件 | `android/keystore/nablan-sideload.jks` |
| 别名 | `nablan` |
| 库密码 / 密钥密码 | `nablan-sideload` |

这把密钥只用于把安装包发到自己的手机。密码写在仓库里，是为了别人能编出同一个可安装的包。不要把它当成 Play 商店的上传密钥。

## 控制台里有什么

- 总览：标语、官网新闻（`GET /api/cocreation/company/news`）、首页展品（`GET /api/art/featured`）。
- 产品：GTA-jhs、GTA-jhs-plus、智能剧场、GTA-jhs-sub、景区商业广场、三D仿真实验室、Ninecraft，以及仓库三条。状态按官网已经公开的说明登记。
- 仓库：项目清单、资料路径、数据遗产。
- 区块链：thyself、hocyn。未登录时官网会要求登录。控制台不内嵌工作台。
- 资源：长三角企业攻略、AXHU攻略、纳布拉人社区、文艺培养皿。站点写明入口已预留、功能尚未接入。
- 志愿：对应官网捐款说明「收款码待配置，暂未开放收款」。控制台不收款、不保存收款码。
- 共创：读取 `GET /api/cocreation`。组织协议、开发工具和虚拟公司是否锁定，都跟接口走。可以提交的状态下使用 `POST /api/cocreation/apply`。
- 邮筒：登录后使用 `GET /api/mailbox`、`POST /api/mailbox/send`、`POST /api/mailbox/read`。未登录时显示官网返回的提示。
- 账号：`GET /api/me`、`POST /api/login`、`POST /api/register`、`POST /api/verify`、`POST /api/resend`、`POST /api/logout`。QQ 邮箱和密码，验证码沿用官网流程。Cookie 存在本应用里。

请求带上 `Origin: https://www.thyself.org.cn`，因为官网账号接口会拒绝其它来源。这不绕过登录。

「在浏览器中打开官网页面」会交给系统浏览器。窗口里没有 WebView。

## 不做的事

- 不把 www.thyself.org.cn 嵌进主界面，也不是通用代码编辑器。
- 不修改官网，不新建后端，不发明支付。
- 不编造销量、在线人数或其它没有接口的数字。
- 不能在 Linux 上编译或公证 macOS 应用。

# 纳布兰

NABLAN 网站的 macOS 全生态功能控制台。它是原生窗口里的操作台，用来查看和办理 [www.thyself.org.cn](https://www.thyself.org.cn) 已经提供的账号、邮筒、共创、新闻和展厅，并按官网目录登记产品、仓库、区块链和资源。

显示名称：纳布兰。Bundle ID：`cn.org.thyself.nablan`。所有者：丰玮 郑。

界面用现在官网的纸墨语言：暖纸底 `#F2EFE6`、纸面 `#ededed`、墨色 `#232323`、白卡片、直角、Arial / PingFang SC，以及官网手写标志。

## 在 Mac 上构建

需要 macOS 14 或更新版本，以及 Xcode 16 或更新版本。这台 Linux 环境不能编出 `.app`。

用 Xcode 打开 `Nablan.xcodeproj`，运行 scheme **Nablan**。

或：

```bash
chmod +x scripts/build-macos.sh
./scripts/build-macos.sh
open "build/DerivedData/Build/Products/Debug/纳布兰.app"
```

签名默认是本机运行。若 Xcode 要求开发团队，在 Signing & Capabilities 中选择你的团队，或保持 Sign to Run Locally。应用沙盒只申请网络客户端权限。

## 窗口预览

`preview/` 是控制台界面的浏览器稿，用来在没有 Mac 时看版面。它不嵌入官网页面。新闻、展品和共创状态使用 2026-12-03 从公开接口读到的内容；登录表单在预览里不提交。

```bash
cd preview
npm install
npm run dev
```

打开 http://127.0.0.1:43123 。

![总览](preview/shots/overview.jpg)

![产品](preview/shots/products.jpg)

![共创](preview/shots/cocreate.jpg)

## 控制台模块

- 总览：标语、官网新闻（`GET /api/cocreation/company/news`）、首页展品（`GET /api/art/featured`）。
- 产品：GTA-jhs、GTA-jhs-plus、智能剧场、GTA-jhs-sub、景区商业广场、三D仿真实验室、Ninecraft，以及仓库三条。
- 仓库：项目清单、资料路径、数据遗产。
- 区块链：thyself、hocyn。未登录时官网会要求登录，控制台只登记状态。
- 资源：长三角企业攻略、AXHU攻略、纳布拉人社区、文艺培养皿。站点写明入口已预留、功能尚未接入。
- 志愿：对应官网捐款说明「收款码待配置，暂未开放收款」。控制台不收款、不保存收款码。
- 共创：读取 `GET /api/cocreation`。客人状态、协议版本、开发工具和虚拟公司是否锁定，都跟接口走。已批准的账号可以提交 `POST /api/cocreation/apply`。
- 邮筒：登录后使用 `GET /api/mailbox`、`POST /api/mailbox/send`、`POST /api/mailbox/read`。未登录时接口返回「请先登录官网账号」。
- 账号：`GET /api/me`、`POST /api/login`、`POST /api/register`、`POST /api/verify`、`POST /api/resend`、`POST /api/logout`。QQ 邮箱 + 密码，验证码沿用官网流程。Cookie 存在本应用里，不和 Safari 共用，也不另建账号库。

请求带上 `Origin: https://www.thyself.org.cn`，因为官网账号接口会拒绝其它来源。这不绕过登录。

「在浏览器中打开官网页面」是单独的系统浏览器动作，窗口里没有网页壳。

## v1 不做的

- 不把 www.thyself.org.cn 嵌进主界面，也不是通用代码编辑器。
- 不修改官网，不新建后端，不发明支付。
- 不能在 Linux 上编译或公证。
- 站主审核列表、全站通知发送还没有做进控制台。共创成员是否解锁，以 `/api/cocreation` 的 `status` 为准。
- 产品页若没有独立接口，控制台只登记官网已经公开的状态，不编造销量或在线人数。
- 预览稿里的登录按钮不发送密码。

## 目录

```
Nablan.xcodeproj    Xcode 工程
Nablan/             SwiftUI 控制台
Brand/              官网标志
preview/            控制台界面预览
scripts/build-macos.sh
```

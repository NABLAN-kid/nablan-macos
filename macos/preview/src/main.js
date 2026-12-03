const news = {
  title: "关于开发两个重要的工具软件的提议",
  published_at: 1796193778152,
  text: "一、纳布兰\nNABLAN网站的集成软件，适配全品种的电子设备和操作系统。\n旨在提高NABLAN的软件开发效率，仅在内部发行。\n二、Reverse AI\n逆向学习ai的集成工具，在现有的开源项目的基础上完成。\n旨在探索ai时代下的新型学习方式，提高学习效率。",
};
const featured = {
  title: "纳布兰",
  text: "NABLAN网站集成软件的初版LOGO",
  imageUrl: "https://www.thyself.org.cn/api/art/media/1",
};
const cocreation = {
  status: "guest",
  ownerConfigured: true,
  agreementVersion: "application-v1",
  line: "请先登录官网账号，再申请加入共创。",
};

const products = [
  ["GTA-jhs", "开发中 · 好友私享", "以九华山为灵感的浏览器开放世界。Desktop 与 Mobile 向受邀好友提供测试。购买与支付尚未开放。", "/game.html"],
  ["GTA-jhs-plus", "开发中 · 尚未发售", "九华山开放世界的新版本，仍在开发。官网说明支付及该版本游戏暂未开放。", "/gta-jhs-plus.html"],
  ["智能剧场", "产品入口", "官网产品目录中的智能剧场。控制台只登记入口，不另造一套剧场数据。", "/entries/theatre/"],
  ["GTA-jhs-sub", "产品入口", "官网产品目录中的 GTA-jhs-sub。", "/entries/gta-jhs-sub/"],
  ["景区商业广场", "产品入口", "官网产品目录中的景区商业广场。", "/entries/yingqu-plaza/"],
  ["三D仿真实验室", "产品入口", "官网产品目录中的三D仿真实验室。", "/entries/3d-lab/"],
  ["Ninecraft", "像素主题网站", "官网首页「像素主题网站」条目。", "/entries/ninecraft/"],
  ["项目清单", "仓库条目", "官网仓库中的项目清单。", "/entries/projects/"],
  ["资料路径", "仓库条目", "官网仓库中的资料路径。", "/entries/references/"],
  ["数据遗产", "仓库条目", "官网仓库中的数据遗产。", "/entries/data-legacy/"],
];
const repository = products.filter((item) => item[1] === "仓库条目");
const blockchain = [
  ["thyself", "需登录", "web3 创作工具。未登录时官网会转到账号登录。控制台不内嵌该工作台。", "/resources/thyself/"],
  ["hocyn", "需登录", "web3 奔现社交。未登录时官网会转到账号登录。控制台不内嵌该工作台。", "/resources/hocyn/"],
];
const resources = [
  ["长三角企业攻略", "入口已预留", "入口已预留，实际功能尚未接入。", "/resource-entries/delta/"],
  ["AXHU攻略", "入口已预留", "入口已预留，实际功能尚未接入。", "/resource-entries/axhu/"],
  ["纳布拉人社区", "入口已预留", "入口已预留，实际功能尚未接入。", "/resource-entries/community/"],
  ["文艺培养皿", "入口已预留", "入口已预留。首页展厅若已发布作品，这里显示官网公开接口返回的当前展品。", "/resource-entries/arts/"],
];

const sections = [
  ["overview", "总览"],
  ["products", "产品"],
  ["repository", "仓库"],
  ["blockchain", "区块链"],
  ["resources", "资源"],
  ["support", "志愿"],
  ["cocreate", "共创"],
  ["mailbox", "邮筒"],
  ["account", "账号"],
];

const state = { section: "overview", entry: null, mode: "login" };
const app = document.querySelector("#app");

function stamp(ms) {
  return new Intl.DateTimeFormat("zh-CN", { dateStyle: "medium", timeStyle: "short" }).format(new Date(ms));
}
function esc(value) {
  return String(value).replace(/[&<>"']/g, (ch) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[ch]));
}
function cards(list) {
  return `<div class="cards">${list.map((item, index) => `
    <button class="entry" type="button" data-entry="${index}">
      <span class="tag">${esc(item[1])}</span>
      <h2>${esc(item[0])}</h2>
      <p>${esc(item[2])}</p>
    </button>`).join("")}</div>`;
}
function detail(item, back) {
  return `
    <button class="line" type="button" data-back="1">返回${esc(back)}</button>
    <p class="tag">${esc(item[1])}</p>
    <h1>${esc(item[0])}</h1>
    <p class="lead">${esc(item[2])}</p>
    <p class="path">${esc(item[3])}</p>
    <p class="note">这一页是控制台里的登记。预览不加载该网页。</p>`;
}

function overview() {
  return `
    <div class="hero">
      <img src="/icon-512.png" alt="">
      <div>
        <p class="kicker">NABLAN</p>
        <h1>纳布兰</h1>
        <p>探索数字世界与真实生活的连接。</p>
      </div>
    </div>
    <p class="lead">网站全生态控制台。账号、邮筒、共创、新闻和展厅读取 www.thyself.org.cn 的现有接口。没有单独的账号库，也不把官网页面嵌进窗口。</p>
    <div class="grid">
      <article class="card">
        <p class="kicker">官网新闻</p>
        <h2>${esc(news.title)}</h2>
        <p>${esc(stamp(news.published_at))}</p>
        <p class="body">${esc(news.text)}</p>
      </article>
      <article class="card work">
        <p class="kicker">首页展品</p>
        <img src="${featured.imageUrl}" alt="">
        <h2>${esc(featured.title)}</h2>
        <p class="body">${esc(featured.text)}</p>
      </article>
    </div>
    <h3>模块</h3>
    <div class="mods">${sections.filter((item) => item[0] !== "overview").map((item) => `<button type="button" data-go="${item[0]}">${item[1]}</button>`).join("")}</div>`;
}

function catalog(title, lead, list) {
  if (state.entry != null) return detail(list[state.entry], title);
  return `<p class="kicker">NABLAN</p><h1>${esc(title)}</h1><p class="lead">${esc(lead)}</p>${cards(list)}`;
}

function resourcesView() {
  const art = `<article class="card"><p class="kicker">当前首页展品</p><h2>${esc(featured.title)}</h2><p class="body">${esc(featured.text)}</p></article>`;
  if (state.entry != null) return detail(resources[state.entry], "资源");
  return `<p class="kicker">NABLAN</p><h1>资源</h1><p class="lead">四个预留入口仍未接入功能。thyself 与 hocyn 在「区块链」。</p>${art}${cards(resources)}`;
}

function support() {
  return `<p class="kicker">志愿</p><h1>捐款</h1>
    <p class="lead">支持 NABLAN 网站运行。官网对话框的说明是：收款码待配置，暂未开放收款。</p>
    <article class="card"><p class="body">控制台不经手收款，也不保存收款码。微信 / 支付宝是否开放，以官网自己的志愿对话框为准。这里不创建支付订单。</p></article>`;
}

function cocreate() {
  return `<p class="kicker">共创</p><h1>组织协议</h1>
    <p class="lead">加入共创需使用官网账号提出申请，经站主审核同意后才可访问开发工具和虚拟公司。当前仅开放加入申请与占位入口。具体合作内容、权责及工具使用规则待站主后续提供。</p>
    <article class="card"><span class="tag">锁定</span><p class="body" style="margin-top:12px">${esc(cocreation.line)}</p><p>协议版本 ${esc(cocreation.agreementVersion)}</p></article>
    <article class="card"><h2>开发工具</h2><p>锁定。仅向经站主批准的共创成员开放。</p></article>
    <article class="card"><h2>虚拟公司</h2><p>锁定。仅向经站主批准的共创成员开放。</p></article>
    <article class="card"><p class="kicker">官网新闻</p><h2>${esc(news.title)}</h2><p class="body">${esc(news.text)}</p></article>`;
}

function mailbox() {
  return `<p class="kicker">邮筒</p><h1>邮筒</h1><p class="lead">登录后使用邮筒。</p>
    <article class="card"><p class="body">请先登录官网账号</p><div class="row"><button class="fill" type="button" data-go="account">前往账号</button></div></article>`;
}

function account() {
  return `<p class="kicker">账号</p><h1>${state.mode === "login" ? "登录" : "注册账号"}</h1>
    <p class="lead">使用 QQ 邮箱和密码。Mac 应用把请求发往官网 /api/login 与 /api/register。此预览不提交密码。</p>
    <div class="seg">
      <button type="button" data-mode="login" aria-current="${state.mode === "login"}">登录</button>
      <button type="button" data-mode="register" aria-current="${state.mode === "register"}">注册账号</button>
    </div>
    <label>QQ 邮箱</label><input type="email" placeholder="你的邮箱@qq.com" disabled>
    <label>密码</label><input type="password" disabled>
    <div class="row"><button class="fill" type="button" disabled>${state.mode === "login" ? "登录" : "注册账号"}</button></div>
    <p class="note">邮箱用于验证和登录。注册账号后，游戏仍需好友邀请。</p>`;
}

function screen() {
  switch (state.section) {
    case "products": return catalog("产品", "官网产品与仓库条目。状态按站点公开说明登记，不另造运营数据。", products);
    case "repository": return catalog("仓库", "项目清单、资料路径和数据遗产。", repository);
    case "blockchain": return catalog("区块链", "thyself 与 hocyn。使用前需要官网账号，控制台不打开内嵌工作台。", blockchain);
    case "resources": return resourcesView();
    case "support": return support();
    case "cocreate": return cocreate();
    case "mailbox": return mailbox();
    case "account": return account();
    default: return overview();
  }
}

function render() {
  app.innerHTML = `
    <div class="desktop">
      <header class="menubar">
        <b>纳布兰</b>
        <button type="button" data-go="overview">总览</button>
        <button type="button" data-go="products">产品</button>
        <button type="button" data-go="mailbox">邮筒</button>
        <button type="button" data-go="account">账号</button>
      </header>
      <div class="stage">
        <section class="window">
          <div class="lights" aria-hidden="true"><i class="r"></i><i class="y"></i><i class="g"></i></div>
          <aside class="side">
            <div class="brand"><img src="/icon-512.png" alt=""><div><strong>纳布兰</strong><span>控制台</span></div></div>
            ${sections.map(([id, title]) => `<button class="nav" type="button" data-go="${id}" aria-current="${state.section === id}">${title}</button>`).join("")}
            <div class="foot">未登录<small>www.thyself.org.cn</small></div>
          </aside>
          <main class="main">${screen()}</main>
        </section>
      </div>
    </div>`;
  app.querySelectorAll("[data-go]").forEach((node) => node.addEventListener("click", () => {
    state.section = node.dataset.go;
    state.entry = null;
    render();
  }));
  app.querySelectorAll("[data-entry]").forEach((node) => node.addEventListener("click", () => {
    state.entry = Number(node.dataset.entry);
    render();
  }));
  app.querySelectorAll("[data-back]").forEach((node) => node.addEventListener("click", () => {
    state.entry = null;
    render();
  }));
  app.querySelectorAll("[data-mode]").forEach((node) => node.addEventListener("click", () => {
    state.mode = node.dataset.mode;
    render();
  }));
}

render();

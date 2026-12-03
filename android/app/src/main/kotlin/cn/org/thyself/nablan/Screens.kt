package cn.org.thyself.nablan

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun SectionBody(store: ConsoleStore, wide: Boolean) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(if (wide) 32.dp else 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        store.banner?.let { banner ->
            Text(
                banner,
                modifier = Modifier.fillMaxWidth().background(Color.White).border(1.dp, PaperLine).padding(12.dp),
                fontSize = 13.sp,
                color = PaperInk,
            )
        }
        when (store.section) {
            ConsoleSection.Overview -> OverviewScreen(store, wide)
            ConsoleSection.Products -> CatalogScreen(
                store,
                title = "产品",
                detail = "官网产品与仓库条目。状态按站点公开说明登记，不另造运营数据。",
                entries = SiteCatalog.products,
                wide = wide,
            )
            ConsoleSection.Repository -> CatalogScreen(
                store,
                title = "仓库",
                detail = "项目清单、资料路径和数据遗产。",
                entries = SiteCatalog.repository,
                wide = wide,
            )
            ConsoleSection.Blockchain -> CatalogScreen(
                store,
                title = "区块链",
                detail = "thyself 与 hocyn。使用前需要官网账号，控制台不打开内嵌工作台。",
                entries = SiteCatalog.blockchain,
                wide = wide,
            )
            ConsoleSection.Resources -> ResourcesScreen(store, wide)
            ConsoleSection.Support -> SupportScreen()
            ConsoleSection.Cocreate -> CocreateScreen(store)
            ConsoleSection.Mailbox -> MailboxScreen(store)
            ConsoleSection.Account -> AccountScreen(store)
        }
    }
}

@Composable
private fun OverviewScreen(store: ConsoleStore, wide: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(22.dp)) {
        Image(painterResource(R.drawable.mark), contentDescription = "纳布兰标志", modifier = Modifier.size(88.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("NABLAN", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp, color = PaperMuted)
            Text("纳布兰", fontFamily = FontFamily.Serif, fontSize = 48.sp, color = PaperInk, lineHeight = 52.sp)
            Text("探索数字世界与真实生活的连接。", fontSize = 16.sp, color = PaperInk)
        }
    }
    Text(
        "网站全生态控制台。账号、邮筒、共创、新闻和展厅读取 www.thyself.org.cn 的现有接口。没有单独的账号库，也不把官网页面嵌进窗口。",
        fontSize = 15.sp,
        color = PaperMuted,
        lineHeight = 22.sp,
        modifier = Modifier.widthIn(max = 640.dp),
    )
    if (wide) {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            NewsCard(store, Modifier.weight(1f))
            ArtCard(store, Modifier.weight(1f))
        }
    } else {
        NewsCard(store)
        ArtCard(store)
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("模块", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PaperMuted)
        val modules = ConsoleSection.entries.filter { it != ConsoleSection.Overview }
        modules.chunked(if (wide) 4 else 2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { section ->
                    Text(
                        section.title,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .background(Color.White)
                            .border(1.dp, PaperLine)
                            .clickable { store.open(section) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                repeat(if (wide) 4 - row.size else 2 - row.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun NewsCard(store: ConsoleStore, modifier: Modifier = Modifier) {
    Column(
        modifier.background(Color.White).border(1.dp, PaperLine).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("官网新闻", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp, color = PaperMuted)
        val news = store.news
        if (news == null) {
            Text("正在读取 /api/cocreation/company/news", fontSize = 14.sp, color = PaperMuted)
        } else {
            Text(news.title, fontFamily = FontFamily.Serif, fontSize = 26.sp, color = PaperInk)
            Text(news.publishedAt.nablanStamp(), fontSize = 12.sp, color = PaperMuted)
            Text(news.text, fontSize = 15.sp, color = PaperInk, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun ArtCard(store: ConsoleStore, modifier: Modifier = Modifier) {
    Column(
        modifier.background(Color.White).border(1.dp, PaperLine).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("首页展品", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp, color = PaperMuted)
        val work = store.featured
        if (work == null) {
            Text("展厅当前没有公开的首页展品。", fontSize = 14.sp, color = PaperMuted)
        } else {
            if (work.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = work.absoluteImageUrl,
                    contentDescription = work.title,
                    modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp).background(PaperSheet),
                    contentScale = ContentScale.Fit,
                )
            }
            Text(work.title, fontFamily = FontFamily.Serif, fontSize = 26.sp)
            Text(work.text, fontSize = 15.sp, color = PaperInk)
        }
    }
}

@Composable
fun CatalogScreen(
    store: ConsoleStore,
    title: String,
    detail: String,
    entries: List<CatalogEntry>,
    wide: Boolean,
    showsHeading: Boolean = true,
) {
    val selected = store.selectedEntry?.takeIf { entries.contains(it) }
    if (selected != null) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Text(
                "返回$title",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = PaperMuted,
                modifier = Modifier.clickable { store.selectedEntry = null },
            )
            StatusLine(selected.status)
            SectionTitle(selected.group, selected.name, selected.summary)
            Text(selected.sitePath, fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = PaperMuted)
            LineButton("在浏览器中打开官网页面") { store.openSite(selected.sitePath) }
            Text(
                "这一页是控制台里的登记。浏览器只在你按下上面的按钮后才打开，窗口本身不加载该网页。",
                fontSize = 13.sp,
                color = PaperMuted,
                modifier = Modifier.widthIn(max = 520.dp),
            )
        }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(22.dp)) {
        if (showsHeading) SectionTitle("NABLAN", title, detail)
        entries.chunked(if (wide) 2 else 1).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { entry ->
                    Column(
                        Modifier
                            .weight(1f)
                            .heightIn(min = 160.dp)
                            .background(Color.White)
                            .border(1.dp, PaperLine)
                            .clickable { store.selectedEntry = entry }
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatusLine(entry.status)
                        Text(entry.name, fontFamily = FontFamily.Serif, fontSize = 26.sp, color = PaperInk)
                        Text(entry.summary, fontSize = 14.sp, color = PaperMuted, lineHeight = 20.sp, maxLines = 3)
                    }
                }
                if (wide && row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ResourcesScreen(store: ConsoleStore, wide: Boolean) {
    if (store.selectedEntry == null || SiteCatalog.resources.none { it == store.selectedEntry }) {
        SectionTitle(
            "NABLAN",
            "资源",
            "四个预留入口仍未接入功能。thyself 与 hocyn 在「区块链」。文艺培养皿下方显示官网展厅当前公开的首页展品。",
        )
        store.featured?.let { work ->
            PaperCard {
                Text("当前首页展品", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PaperMuted)
                Spacer(Modifier.height(8.dp))
                Text(work.title, fontFamily = FontFamily.Serif, fontSize = 28.sp)
                Spacer(Modifier.height(8.dp))
                Text(work.text, fontSize = 15.sp)
            }
        }
    }
    CatalogScreen(store, "资源", "预留入口。", SiteCatalog.resources, wide, showsHeading = false)
}

@Composable
private fun SupportScreen() {
    SectionTitle("志愿", "捐款", "支持 NABLAN 网站运行。官网对话框的说明是：收款码待配置，暂未开放收款。")
    PaperCard(Modifier.widthIn(max = 640.dp)) {
        Text("控制台不经手收款，也不保存收款码。微信 / 支付宝是否开放，以官网自己的志愿对话框为准。", fontSize = 15.sp, color = PaperInk)
        Spacer(Modifier.height(10.dp))
        Text("这里不创建支付订单，也不接入新的付款服务。", fontSize = 14.sp, color = PaperMuted)
    }
}

@Composable
private fun CocreateScreen(store: ConsoleStore) {
    var reason by rememberSaveable { mutableStateOf("") }
    SectionTitle(
        "共创",
        "组织协议",
        "加入共创需使用官网账号提出申请，经站主审核同意后才可访问开发工具和虚拟公司。当前仅开放加入申请与占位入口。具体合作内容、权责及工具使用规则待站主后续提供。",
    )
    val state = store.cocreation
    if (state == null) {
        Text(store.cocreateMessage ?: "正在读取申请状态…", color = PaperMuted)
    } else {
        PaperCard {
            StatusLine(if (state.toolsUnlocked) "已开放" else "锁定")
            Spacer(Modifier.height(12.dp))
            Text(state.statusLine, fontSize = 16.sp)
            state.agreementVersion?.let {
                Spacer(Modifier.height(8.dp))
                Text("协议版本 $it", fontSize = 13.sp, color = PaperMuted)
            }
            val note = state.application?.reviewNote
            if (!note.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text("审核说明：$note", fontSize = 14.sp)
            }
        }
        Gate("开发工具", "/co-create/tools/", state.toolsUnlocked, store)
        Gate("虚拟公司", "/co-create/company/", state.toolsUnlocked, store)
        if (state.ownerConfigured && state.status in listOf("none", "rejected")) {
            Column(Modifier.widthIn(max = 560.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("申请说明（选填，最多 1000 字）", fontSize = 13.sp, color = PaperMuted)
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it.take(1000) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 90.dp),
                    colors = fieldColors(),
                )
                FillButton(if (store.busy) "正在提交…" else "申请加入共创", enabled = !store.busy) {
                    store.applyCocreation(reason.take(1000))
                }
            }
        }
    }
    store.cocreateMessage?.let { Notice(it) }
    store.news?.let { news ->
        PaperCard {
            Text("官网新闻", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PaperMuted)
            Spacer(Modifier.height(8.dp))
            Text(news.title, fontFamily = FontFamily.Serif, fontSize = 28.sp)
            Spacer(Modifier.height(8.dp))
            Text(news.text, fontSize = 15.sp, lineHeight = 22.sp)
        }
    }
}

@Composable
private fun Gate(name: String, path: String, unlocked: Boolean, store: ConsoleStore) {
    Row(
        Modifier.fillMaxWidth().background(Color.White).border(1.dp, PaperLine).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(name, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            Text(
                if (unlocked) "已向当前账号开放" else "锁定。仅向经站主批准的共创成员开放。",
                fontSize = 13.sp,
                color = PaperMuted,
            )
        }
        if (unlocked) {
            LineButton("在浏览器中打开") { store.openSite(path) }
        } else {
            StatusLine("锁定")
        }
    }
}

@Composable
private fun MailboxScreen(store: ConsoleStore) {
    var tab by rememberSaveable { mutableStateOf("inbox") }
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    SectionTitle("邮筒", "来信", if (store.signedIn) "收件、发信和已发送来自官网邮筒接口。" else "登录后使用邮筒。")
    if (!store.signedIn) {
        PaperCard {
            Text("请先登录官网账号", fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))
            FillButton("前往账号") { store.open(ConsoleSection.Account) }
        }
        return
    }
    val box = store.mailbox
    if (box == null) {
        Text(store.mailMessage ?: "正在连接…", color = PaperMuted)
        LineButton("重试") { store.open(ConsoleSection.Mailbox) }
        return
    }
    val tabs = buildList {
        add("收件" to "inbox")
        add("发信" to "compose")
        add("已发送" to "sent")
        if (box.owner) add("站务" to "owner")
    }
    Row(Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
        tabs.forEach { (label, value) ->
            val on = tab == value
            Text(
                label,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 36.dp)
                    .background(if (on) PaperIntro else Color.White)
                    .border(1.dp, if (on) PaperIntro else PaperLine)
                    .clickable { tab = value }
                    .padding(vertical = 8.dp),
                color = if (on) Color.White else PaperInk,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
    if (tab == "compose") {
        Column(Modifier.widthIn(max = 560.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PaperField("标题", title) { title = it }
            Text("消息", fontSize = 13.sp, color = PaperMuted)
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
                colors = fieldColors(),
            )
            FillButton(
                if (store.busy) "正在发送…" else "发送",
                enabled = !store.busy && title.isNotBlank() && body.isNotBlank(),
            ) {
                val currentTitle = title
                val currentBody = body
                store.sendMail(currentTitle, currentBody) {
                    title = ""
                    body = ""
                    tab = "sent"
                }
            }
        }
    } else {
        val letters = when (tab) {
            "sent" -> box.sent
            "owner" -> box.received.orEmpty()
            else -> box.inbox
        }
        if (letters.isEmpty()) {
            Text("暂无消息", color = PaperMuted)
        } else {
            letters.forEach { letter ->
                PaperCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            (if (letter.unread == true) "● " else "") + letter.title,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        Text(letter.created.nablanStamp(), fontSize = 12.sp, color = PaperMuted)
                    }
                    if (tab == "owner" && letter.userId != null) {
                        Spacer(Modifier.height(6.dp))
                        Text("账号 #${letter.userId}", fontSize = 12.sp, color = PaperMuted)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(letter.body, fontSize = 14.sp)
                    if (tab == "inbox" && letter.unread == true) {
                        Spacer(Modifier.height(10.dp))
                        LineButton("标为已读") { store.markRead(letter.id) }
                    }
                }
            }
        }
    }
    if (store.mailMessage != null && store.mailbox != null) Notice(store.mailMessage.orEmpty())
}

@Composable
private fun AccountScreen(store: ConsoleStore) {
    var registering by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    val user = store.user
    SectionTitle(
        "账号",
        when {
            user != null -> "我的账号"
            registering -> "注册账号"
            else -> "登录"
        },
        if (user != null) {
            "会话保存在这台手机的官网 Cookie 里，和系统浏览器不共用。"
        } else {
            "使用 QQ 邮箱和密码。请求发往官网 /api/login 与 /api/register，不另建账号库。"
        },
    )
    if (user != null) {
        PaperCard(Modifier.widthIn(max = 460.dp)) {
            Text("已验证的 QQ 邮箱", fontSize = 13.sp, color = PaperMuted)
            Spacer(Modifier.height(8.dp))
            Text(user.email, fontSize = 18.sp)
            if (user.id.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text("账号 #${user.id}", fontSize = 13.sp, color = PaperMuted)
            }
        }
        LineButton(if (store.busy) "正在退出…" else "退出登录", enabled = !store.busy) { store.signOut() }
    } else if (store.pendingChallenge != null) {
        PaperField("邮箱验证码", code, keyboard = KeyboardType.Number) { code = it.filter { ch -> ch.isDigit() }.take(8) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FillButton(if (store.busy) "正在验证…" else "验证", enabled = !store.busy && code.length >= 8) {
                store.verify(code)
            }
            LineButton("重新发送验证码", enabled = !store.busy) { store.resendCode() }
        }
    } else {
        Segmented(listOf("登录" to false, "注册账号" to true), registering) { registering = it }
        PaperField("QQ 邮箱", email, keyboard = KeyboardType.Email) { email = it.trim() }
        PaperField("密码", password, secure = true, onValueChange = { password = it })
        if (registering) {
            PaperField("确认密码", confirm, secure = true, onValueChange = { confirm = it })
            Text("至少 12 个字符，请使用独立的网站密码。", fontSize = 13.sp, color = PaperMuted)
        }
        FillButton(
            if (store.busy) "正在提交…" else if (registering) "注册账号" else "登录",
            enabled = !store.busy && email.contains("@qq.com") && password.isNotEmpty(),
        ) {
            if (registering && password != confirm) {
                store.accountMessage = "两次密码不一致，请重新输入。"
            } else {
                store.signIn(email, password, registering)
            }
        }
        Text(
            "邮箱用于验证和登录。注册账号后，游戏仍需好友邀请。",
            fontSize = 13.sp,
            color = PaperMuted,
            modifier = Modifier.widthIn(max = 460.dp),
        )
    }
    store.accountMessage?.let { Notice(it) }
}

@Composable
fun AboutBody() {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.mark), contentDescription = "纳布兰标志", modifier = Modifier.size(72.dp))
        Column {
            Text("纳布兰", fontFamily = FontFamily.Serif, fontSize = 32.sp)
            Text("NABLAN", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp, color = PaperMuted)
        }
    }
    Text("探索数字世界与真实生活的连接。", fontSize = 16.sp)
    Text("网站全生态功能控制台。所有者 丰玮 郑。", fontSize = 14.sp, color = PaperMuted)
    Text("版本 1.0.0 (2)", fontSize = 13.sp, color = PaperMuted)
    Text("© 2026 NABLAN", fontSize = 12.sp, color = PaperMuted)
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = PaperInk,
    unfocusedTextColor = PaperInk,
    focusedBorderColor = PaperInk,
    unfocusedBorderColor = PaperLine,
    focusedContainerColor = PaperQuiet,
    unfocusedContainerColor = PaperQuiet,
    cursorColor = PaperInk,
)

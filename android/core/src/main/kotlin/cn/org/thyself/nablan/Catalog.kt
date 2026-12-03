package cn.org.thyself.nablan

enum class ConsoleSection(val title: String) {
    Overview("总览"),
    Products("产品"),
    Repository("仓库"),
    Blockchain("区块链"),
    Resources("资源"),
    Support("志愿"),
    Cocreate("共创"),
    Mailbox("邮筒"),
    Account("账号");

    companion object {
        fun fromRaw(raw: String?): ConsoleSection =
            entries.firstOrNull { it.name == raw } ?: Overview
    }
}

data class CatalogEntry(
    val id: String,
    val name: String,
    val group: String,
    val status: String,
    val summary: String,
    val sitePath: String,
)

object SiteCatalog {
    const val ORIGIN = "https://www.thyself.org.cn"

    val products: List<CatalogEntry> = listOf(
        CatalogEntry(
            id = "gta",
            name = "GTA-jhs",
            group = "产品",
            status = "开发中 · 好友私享",
            summary = "以九华山为灵感的浏览器开放世界。Desktop 与 Mobile 向受邀好友提供测试。购买与支付尚未开放。",
            sitePath = "/game.html",
        ),
        CatalogEntry(
            id = "plus",
            name = "GTA-jhs-plus",
            group = "产品",
            status = "开发中 · 尚未发售",
            summary = "九华山开放世界的新版本，仍在开发。官网说明支付及该版本游戏暂未开放。",
            sitePath = "/gta-jhs-plus.html",
        ),
        CatalogEntry(
            id = "theatre",
            name = "智能剧场",
            group = "产品",
            status = "产品入口",
            summary = "官网产品目录中的智能剧场。控制台只登记入口，不另造一套剧场数据。",
            sitePath = "/entries/theatre/",
        ),
        CatalogEntry(
            id = "sub",
            name = "GTA-jhs-sub",
            group = "产品",
            status = "产品入口",
            summary = "官网产品目录中的 GTA-jhs-sub。",
            sitePath = "/entries/gta-jhs-sub/",
        ),
        CatalogEntry(
            id = "plaza",
            name = "景区商业广场",
            group = "产品",
            status = "产品入口",
            summary = "官网产品目录中的景区商业广场。",
            sitePath = "/entries/yingqu-plaza/",
        ),
        CatalogEntry(
            id = "lab",
            name = "三D仿真实验室",
            group = "产品",
            status = "产品入口",
            summary = "官网产品目录中的三D仿真实验室。",
            sitePath = "/entries/3d-lab/",
        ),
        CatalogEntry(
            id = "ninecraft",
            name = "Ninecraft",
            group = "产品",
            status = "像素主题网站",
            summary = "官网首页「像素主题网站」条目。",
            sitePath = "/entries/ninecraft/",
        ),
        CatalogEntry(
            id = "projects",
            name = "项目清单",
            group = "仓库",
            status = "仓库条目",
            summary = "官网仓库中的项目清单。",
            sitePath = "/entries/projects/",
        ),
        CatalogEntry(
            id = "references",
            name = "资料路径",
            group = "仓库",
            status = "仓库条目",
            summary = "官网仓库中的资料路径。",
            sitePath = "/entries/references/",
        ),
        CatalogEntry(
            id = "legacy",
            name = "数据遗产",
            group = "仓库",
            status = "仓库条目",
            summary = "官网仓库中的数据遗产。",
            sitePath = "/entries/data-legacy/",
        ),
    )

    val repository: List<CatalogEntry> = products.filter { it.group == "仓库" }

    val blockchain: List<CatalogEntry> = listOf(
        CatalogEntry(
            id = "thyself",
            name = "thyself",
            group = "区块链",
            status = "需登录",
            summary = "web3 创作工具。未登录时官网会转到账号登录。控制台不内嵌该工作台。",
            sitePath = "/resources/thyself/",
        ),
        CatalogEntry(
            id = "hocyn",
            name = "hocyn",
            group = "区块链",
            status = "需登录",
            summary = "web3 奔现社交。未登录时官网会转到账号登录。控制台不内嵌该工作台。",
            sitePath = "/resources/hocyn/",
        ),
    )

    val resources: List<CatalogEntry> = listOf(
        CatalogEntry(
            id = "delta",
            name = "长三角企业攻略",
            group = "资源",
            status = "入口已预留",
            summary = "入口已预留，实际功能尚未接入。",
            sitePath = "/resource-entries/delta/",
        ),
        CatalogEntry(
            id = "axhu",
            name = "AXHU攻略",
            group = "资源",
            status = "入口已预留",
            summary = "入口已预留，实际功能尚未接入。",
            sitePath = "/resource-entries/axhu/",
        ),
        CatalogEntry(
            id = "community",
            name = "纳布拉人社区",
            group = "资源",
            status = "入口已预留",
            summary = "入口已预留，实际功能尚未接入。",
            sitePath = "/resource-entries/community/",
        ),
        CatalogEntry(
            id = "arts",
            name = "文艺培养皿",
            group = "资源",
            status = "入口已预留",
            summary = "入口已预留。首页展厅若已发布作品，总览和本页会显示官网公开接口返回的当前展品。",
            sitePath = "/resource-entries/arts/",
        ),
    )

    fun absolute(path: String): String {
        if (path.startsWith("http://") || path.startsWith("https://")) return path
        return ORIGIN + if (path.startsWith("/")) path else "/$path"
    }
}

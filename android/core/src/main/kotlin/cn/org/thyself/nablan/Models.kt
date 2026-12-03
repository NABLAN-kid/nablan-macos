package cn.org.thyself.nablan

import org.json.JSONArray
import org.json.JSONObject

data class AccountUser(val id: String, val email: String)

data class AuthResult(
    val user: AccountUser?,
    val verificationRequired: Boolean,
    val challenge: String?,
    val resendAfter: Int?,
    val email: String?,
)

data class CocreationApplication(
    val status: String?,
    val reason: String?,
    val reviewNote: String?,
)

data class CocreationState(
    val userId: String?,
    val owner: Boolean,
    val ownerConfigured: Boolean,
    val status: String,
    val agreementVersion: String?,
    val application: CocreationApplication?,
) {
    val toolsUnlocked: Boolean get() = status == "approved"

    val statusLine: String
        get() {
            if (!ownerConfigured) return "站主审核尚未配置，暂不能提交申请。"
            return when (status) {
                "guest" -> "请先登录官网账号，再申请加入共创。"
                "none" -> "尚未申请。开发工具与虚拟公司已锁定。"
                "pending" -> "申请待审核。开发工具与虚拟公司已锁定。"
                "approved" -> "已加入共创。开发工具与虚拟公司已开放。"
                "rejected" -> "申请未获批准或资格已撤销，可以重新申请。"
                else -> status
            }
        }
}

data class NewsItem(
    val id: Int,
    val title: String,
    val text: String,
    val version: Int,
    val publishedAt: Long,
)

data class FeaturedWork(
    val id: Int,
    val title: String,
    val text: String,
    val createdAt: Long,
    val imageUrl: String,
) {
    val absoluteImageUrl: String get() = SiteCatalog.absolute(imageUrl)
}

data class Letter(
    val id: Int,
    val title: String,
    val body: String,
    val created: Long,
    val unread: Boolean?,
    val userId: Int?,
)

data class MailboxBox(
    val accountId: String?,
    val owner: Boolean,
    val inbox: List<Letter>,
    val sent: List<Letter>,
    val received: List<Letter>?,
)

private fun JSONObject.text(key: String): String? {
    if (!has(key) || isNull(key)) return null
    return get(key).toString()
}

private fun JSONObject.flexId(key: String): String? {
    if (!has(key) || isNull(key)) return null
    val value = get(key)
    return when (value) {
        is Number -> {
            val asLong = value.toLong()
            if (value.toDouble() == asLong.toDouble()) asLong.toString() else value.toString()
        }
        else -> value.toString()
    }
}

private fun JSONObject.longValue(key: String): Long {
    val value = get(key)
    return when (value) {
        is Number -> value.toLong()
        else -> value.toString().toDouble().toLong()
    }
}

fun parseUser(json: JSONObject): AccountUser =
    AccountUser(id = json.flexId("id").orEmpty(), email = json.optString("email"))

fun parseAuth(json: JSONObject): AuthResult = AuthResult(
    user = json.optJSONObject("user")?.let(::parseUser),
    verificationRequired = json.optBoolean("verificationRequired", false),
    challenge = json.text("challenge"),
    resendAfter = if (json.has("resendAfter") && !json.isNull("resendAfter")) json.optInt("resendAfter") else null,
    email = json.text("email"),
)

fun parseCocreation(json: JSONObject): CocreationState {
    val application = json.optJSONObject("application")?.let {
        CocreationApplication(
            status = it.text("status"),
            reason = it.text("reason"),
            reviewNote = it.text("reviewNote"),
        )
    }
    return CocreationState(
        userId = json.flexId("userId"),
        owner = if (json.has("owner") && !json.isNull("owner")) json.optBoolean("owner") else false,
        ownerConfigured = if (json.has("ownerConfigured") && !json.isNull("ownerConfigured")) json.optBoolean("ownerConfigured") else false,
        status = json.text("status") ?: "guest",
        agreementVersion = json.text("agreementVersion"),
        application = application,
    )
}

fun parseNews(json: JSONObject): NewsItem? {
    val item = json.optJSONObject("published") ?: return null
    return NewsItem(
        id = item.optInt("id"),
        title = item.optString("title"),
        text = item.optString("text"),
        version = item.optInt("version"),
        publishedAt = item.longValue("published_at"),
    )
}

fun parseFeatured(json: JSONObject): FeaturedWork? {
    val work = json.optJSONObject("work") ?: return null
    return FeaturedWork(
        id = work.optInt("id"),
        title = work.optString("title"),
        text = work.optString("text"),
        createdAt = if (work.has("createdAt") && !work.isNull("createdAt")) work.longValue("createdAt") else 0L,
        imageUrl = work.optString("imageUrl"),
    )
}

private fun parseLetters(array: JSONArray): List<Letter> = buildList {
    for (index in 0 until array.length()) {
        val item = array.getJSONObject(index)
        add(
            Letter(
                id = item.optInt("id"),
                title = item.optString("title"),
                body = item.optString("body"),
                created = if (item.has("created") && !item.isNull("created")) item.longValue("created") else 0L,
                unread = if (item.has("unread") && !item.isNull("unread")) item.optBoolean("unread") else null,
                userId = if (item.has("user_id") && !item.isNull("user_id")) item.optInt("user_id") else null,
            ),
        )
    }
}

fun parseMailbox(json: JSONObject): MailboxBox = MailboxBox(
    accountId = json.flexId("accountId"),
    owner = if (json.has("owner") && !json.isNull("owner")) json.optBoolean("owner") else false,
    inbox = json.optJSONArray("inbox")?.let(::parseLetters) ?: emptyList(),
    sent = json.optJSONArray("sent")?.let(::parseLetters) ?: emptyList(),
    received = if (json.has("received") && !json.isNull("received")) parseLetters(json.getJSONArray("received")) else null,
)

fun parseUnread(json: JSONObject): Int =
    if (json.has("unread") && !json.isNull("unread")) json.optInt("unread") else 0

fun errorMessage(body: String, status: Int): String {
    val parsed = runCatching { JSONObject(body).text("error") }.getOrNull()
    return parsed?.takeIf { it.isNotBlank() } ?: "官网返回 $status"
}

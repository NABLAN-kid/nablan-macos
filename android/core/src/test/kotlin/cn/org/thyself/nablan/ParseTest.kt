package cn.org.thyself.nablan

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParseTest {
    @Test
    fun newsUsesThePublicPayload() {
        val news = parseNews(
            JSONObject(
                """
                {"published":{"id":1,"title":"关于开发两个重要的工具软件的提议","text":"一、纳布兰","version":1,"published_at":1796193778152}}
                """.trimIndent(),
            ),
        )
        assertEquals("关于开发两个重要的工具软件的提议", news?.title)
        assertEquals(1796193778152L, news?.publishedAt)
    }

    @Test
    fun featuredImageStaysOnTheOfficialHost() {
        val work = parseFeatured(
            JSONObject("""{"work":{"id":1,"title":"纳布兰","text":"初版LOGO","createdAt":1796194104248,"imageUrl":"/api/art/media/1"},"version":1}"""),
        )
        assertEquals("https://www.thyself.org.cn/api/art/media/1", work?.absoluteImageUrl)
    }

    @Test
    fun guestCocreationStaysLocked() {
        val state = parseCocreation(
            JSONObject("""{"userId":null,"owner":false,"ownerConfigured":true,"status":"guest","application":null,"agreementVersion":"application-v1"}"""),
        )
        assertEquals("请先登录官网账号，再申请加入共创。", state.statusLine)
        assertFalse(state.toolsUnlocked)
        assertEquals("application-v1", state.agreementVersion)
    }

    @Test
    fun numericUserIdBecomesText() {
        val auth = parseAuth(JSONObject("""{"user":{"id":42,"email":"person@qq.com"}}"""))
        assertEquals("42", auth.user?.id)
        assertEquals("person@qq.com", auth.user?.email)
    }

    @Test
    fun verificationChallengeIsKept() {
        val auth = parseAuth(
            JSONObject("""{"verificationRequired":true,"challenge":"abc","resendAfter":60,"email":"person@qq.com"}"""),
        )
        assertTrue(auth.verificationRequired)
        assertEquals("abc", auth.challenge)
        assertEquals(60, auth.resendAfter)
        assertNull(auth.user)
    }

    @Test
    fun mailboxAcceptsNumericAccountId() {
        val box = parseMailbox(
            JSONObject("""{"accountId":7,"owner":false,"inbox":[{"id":3,"title":"你好","body":"在吗","created":1796193778152,"unread":true}],"sent":[]}"""),
        )
        assertEquals("7", box.accountId)
        assertEquals(1, box.inbox.size)
        assertTrue(box.inbox.first().unread == true)
        assertNull(box.received)
    }

    @Test
    fun catalogDoesNotInventLiveMetrics() {
        assertEquals(7, SiteCatalog.products.count { it.group == "产品" })
        assertEquals(listOf("项目清单", "资料路径", "数据遗产"), SiteCatalog.repository.map { it.name })
        assertTrue(SiteCatalog.resources.all { it.status == "入口已预留" })
        assertTrue(SiteCatalog.blockchain.all { it.status == "需登录" })
    }
}

package cn.org.thyself.nablan

import android.content.Context
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * 只访问 www.thyself.org.cn 已经公开的 JSON 接口。
 * Cookie 存在本应用里，不另建账号库，也不嵌入官网页面。
 */
class ApiClient(context: Context) {
    private val jar = PrefCookieJar(context.applicationContext)
    private val http = OkHttpClient.Builder()
        .cookieJar(jar)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()

    fun get(path: String): JSONObject = send(path, "GET", null)

    fun post(path: String, body: JSONObject): JSONObject = send(path, "POST", body)

    private fun send(path: String, method: String, body: JSONObject?): JSONObject {
        val suffix = if (path.startsWith("/")) path else "/$path"
        val request = Request.Builder()
            .url(SiteCatalog.ORIGIN + suffix)
            .header("Accept", "application/json")
            .header("Origin", SiteCatalog.ORIGIN)
            .header("Referer", SiteCatalog.ORIGIN + "/")
        if (body != null) {
            request.header("Content-Type", "application/json; charset=utf-8")
            request.method(method, body.toString().toRequestBody(JSON))
        } else {
            request.method(method, null)
        }
        try {
            http.newCall(request.build()).execute().use { response ->
                val text = response.body?.string().orEmpty()
                if (response.code !in 200..299) {
                    throw ApiException(errorMessage(text, response.code))
                }
                if (text.isBlank()) return JSONObject()
                return try {
                    JSONObject(text)
                } catch (_: Exception) {
                    throw ApiException("官网返回了无法识别的内容。")
                }
            }
        } catch (error: ApiException) {
            throw error
        } catch (error: Exception) {
            throw ApiException(error.message ?: "无法连接官网")
        }
    }

    private companion object {
        val JSON = "application/json; charset=utf-8".toMediaType()
    }
}

class ApiException(message: String) : Exception(message)

class PrefCookieJar(context: Context) : CookieJar {
    private val prefs = context.getSharedPreferences("nablan.cookies", Context.MODE_PRIVATE)
    private val lock = Any()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        synchronized(lock) {
            val current = loadAll().toMutableList()
            for (cookie in cookies) {
                current.removeAll { it.name == cookie.name && it.domain == cookie.domain && it.path == cookie.path }
                current.add(cookie)
            }
            persist(current)
        }
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        synchronized(lock) {
            val now = System.currentTimeMillis()
            val fresh = loadAll().filter { it.expiresAt >= now }
            persist(fresh)
            return fresh.filter { it.matches(url) }
        }
    }

    private fun loadAll(): List<Cookie> {
        val raw = prefs.getString(KEY, "[]") ?: "[]"
        val array = JSONArray(raw)
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                val builder = Cookie.Builder()
                    .name(item.getString("name"))
                    .value(item.getString("value"))
                    .path(item.optString("path", "/"))
                    .expiresAt(item.optLong("expiresAt", Long.MAX_VALUE))
                val domain = item.getString("domain")
                if (item.optBoolean("hostOnly")) builder.hostOnlyDomain(domain) else builder.domain(domain)
                if (item.optBoolean("secure")) builder.secure()
                if (item.optBoolean("httpOnly")) builder.httpOnly()
                add(builder.build())
            }
        }
    }

    private fun persist(cookies: List<Cookie>) {
        val array = JSONArray()
        for (cookie in cookies) {
            array.put(
                JSONObject()
                    .put("name", cookie.name)
                    .put("value", cookie.value)
                    .put("domain", cookie.domain)
                    .put("path", cookie.path)
                    .put("expiresAt", cookie.expiresAt)
                    .put("secure", cookie.secure)
                    .put("httpOnly", cookie.httpOnly)
                    .put("hostOnly", cookie.hostOnly),
            )
        }
        prefs.edit().putString(KEY, array.toString()).apply()
    }

    private companion object {
        const val KEY = "cookies"
    }
}

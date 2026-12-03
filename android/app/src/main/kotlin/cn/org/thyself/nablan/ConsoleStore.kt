package cn.org.thyself.nablan

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class ConsoleStore(application: Application) : AndroidViewModel(application) {
    private val api = ApiClient(application)
    private val prefs = application.getSharedPreferences("nablan.console", Application.MODE_PRIVATE)

    var section by mutableStateOf(ConsoleSection.fromRaw(prefs.getString("section", null)))
    var selectedEntry by mutableStateOf<CatalogEntry?>(null)
    var user by mutableStateOf<AccountUser?>(null)
    var cocreation by mutableStateOf<CocreationState?>(null)
    var news by mutableStateOf<NewsItem?>(null)
    var featured by mutableStateOf<FeaturedWork?>(null)
    var mailbox by mutableStateOf<MailboxBox?>(null)
    var unread by mutableIntStateOf(0)
    var busy by mutableStateOf(false)
    var banner by mutableStateOf<String?>(null)
    var accountMessage by mutableStateOf<String?>(null)
    var mailMessage by mutableStateOf<String?>(null)
    var cocreateMessage by mutableStateOf<String?>(null)
    var pendingChallenge by mutableStateOf<String?>(null)
    var pendingEmail by mutableStateOf<String?>(null)

    val signedIn: Boolean get() = user != null

    private var unreadJob: Job? = null

    init {
        refreshAll()
    }

    fun open(next: ConsoleSection) {
        section = next
        selectedEntry = null
        prefs.edit().putString("section", next.name).apply()
        if (next == ConsoleSection.Mailbox && signedIn) {
            viewModelScope.launch { loadMailbox() }
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            banner = null
            refreshSession()
            loadNews()
            loadFeatured()
            loadCocreation()
            if (signedIn) {
                loadMailbox()
                startUnreadLoop()
            }
        }
    }

    fun signIn(email: String, password: String, registering: Boolean) {
        viewModelScope.launch {
            busy = true
            accountMessage = null
            val route = if (registering) "/api/register" else "/api/login"
            try {
                val result = parseAuth(
                    io {
                        api.post(
                            route,
                            JSONObject()
                                .put("email", email)
                                .put("password", password)
                                .put("lang", "zh"),
                        )
                    },
                )
                absorb(result, email)
            } catch (error: Exception) {
                accountMessage = error.message
            } finally {
                busy = false
            }
        }
    }

    fun verify(code: String) {
        val challenge = pendingChallenge ?: return
        viewModelScope.launch {
            busy = true
            accountMessage = null
            try {
                val result = parseAuth(
                    io {
                        api.post(
                            "/api/verify",
                            JSONObject().put("challenge", challenge).put("code", code),
                        )
                    },
                )
                absorb(result, pendingEmail.orEmpty())
            } catch (error: Exception) {
                accountMessage = error.message
            } finally {
                busy = false
            }
        }
    }

    fun resendCode() {
        val challenge = pendingChallenge ?: return
        viewModelScope.launch {
            busy = true
            try {
                val result = parseAuth(io { api.post("/api/resend", JSONObject().put("challenge", challenge)) })
                result.challenge?.let { pendingChallenge = it }
                accountMessage = "验证码已重新发送。"
            } catch (error: Exception) {
                accountMessage = error.message
            } finally {
                busy = false
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            busy = true
            try {
                io { api.post("/api/logout", JSONObject()) }
            } catch (error: Exception) {
                accountMessage = error.message
            } finally {
                busy = false
            }
            user = null
            mailbox = null
            unread = 0
            pendingChallenge = null
            unreadJob?.cancel()
            loadCocreation()
        }
    }

    fun applyCocreation(reason: String) {
        val version = cocreation?.agreementVersion ?: return
        viewModelScope.launch {
            busy = true
            cocreateMessage = null
            try {
                cocreation = parseCocreation(
                    io {
                        api.post(
                            "/api/cocreation/apply",
                            JSONObject()
                                .put("accepted", true)
                                .put("reason", reason)
                                .put("agreementVersion", version),
                        )
                    },
                )
                cocreateMessage = "已保存。"
            } catch (error: Exception) {
                cocreateMessage = error.message
            } finally {
                busy = false
            }
        }
    }

    fun sendMail(title: String, body: String, onSent: () -> Unit) {
        viewModelScope.launch {
            busy = true
            mailMessage = null
            try {
                io { api.post("/api/mailbox/send", JSONObject().put("title", title).put("body", body)) }
                mailMessage = "已发送"
                loadMailbox()
                onSent()
            } catch (error: Exception) {
                mailMessage = error.message
            } finally {
                busy = false
            }
        }
    }

    fun markRead(id: Int) {
        viewModelScope.launch {
            try {
                io { api.post("/api/mailbox/read", JSONObject().put("id", id)) }
                loadMailbox()
                refreshUnread()
            } catch (error: Exception) {
                mailMessage = error.message
            }
        }
    }

    fun openSite(path: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(SiteCatalog.absolute(path)))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        getApplication<Application>().startActivity(intent)
    }

    private suspend fun refreshSession() {
        try {
            val me = io { api.get("/api/me") }
            user = me.optJSONObject("user")?.let(::parseUser)
            if (user == null) {
                mailbox = null
                unread = 0
            }
        } catch (error: Exception) {
            banner = error.message
        }
    }

    private suspend fun loadNews() {
        try {
            news = parseNews(io { api.get("/api/cocreation/company/news") })
        } catch (error: Exception) {
            if (news == null) banner = error.message
        }
    }

    private suspend fun loadFeatured() {
        try {
            featured = parseFeatured(io { api.get("/api/art/featured") })
        } catch (_: Exception) {
            featured = null
        }
    }

    private suspend fun loadCocreation() {
        try {
            cocreation = parseCocreation(io { api.get("/api/cocreation") })
            cocreateMessage = null
        } catch (error: Exception) {
            cocreateMessage = error.message
        }
    }

    private suspend fun loadMailbox() {
        if (!signedIn) {
            mailbox = null
            return
        }
        try {
            mailbox = parseMailbox(io { api.get("/api/mailbox") })
            mailMessage = null
        } catch (error: Exception) {
            mailMessage = error.message
        }
    }

    private suspend fun absorb(result: AuthResult, fallbackEmail: String) {
        if (result.verificationRequired && result.challenge != null) {
            pendingChallenge = result.challenge
            pendingEmail = result.email ?: fallbackEmail
            accountMessage = "验证码已发到 ${pendingEmail ?: "QQ 邮箱"}。请输入 8 位数字。"
            return
        }
        pendingChallenge = null
        if (result.user != null) {
            user = result.user
            accountMessage = null
            loadCocreation()
            loadMailbox()
            startUnreadLoop()
            return
        }
        val me = io { api.get("/api/me") }
        user = me.optJSONObject("user")?.let(::parseUser)
        if (user != null) {
            loadCocreation()
            loadMailbox()
            startUnreadLoop()
        }
    }

    private fun startUnreadLoop() {
        unreadJob?.cancel()
        unreadJob = viewModelScope.launch {
            while (isActive) {
                refreshUnread()
                delay(45_000)
            }
        }
    }

    private suspend fun refreshUnread() {
        if (!signedIn) return
        unread = try {
            parseUnread(io { api.get("/api/mailbox/status") })
        } catch (_: Exception) {
            0
        }
    }

    private suspend fun <T> io(block: () -> T): T = withContext(Dispatchers.IO) { block() }
}

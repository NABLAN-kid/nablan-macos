import AppKit
import Foundation
import Observation

@MainActor
@Observable
final class ConsoleStore {
    var section: ConsoleSection = .overview
    var selectedEntry: CatalogEntry?
    var user: AccountUser?
    var cocreation: CocreationState?
    var news: CompanyNews.Item?
    var featured: FeaturedWork.Work?
    var mailbox: MailboxBox?
    var unread = 0
    var busy = false
    var banner: String?
    var accountMessage: String?
    var mailMessage: String?
    var cocreateMessage: String?

    var pendingChallenge: String?
    var pendingEmail: String?
    var resendAt: Date?

    private var unreadTask: Task<Void, Never>?

    var signedIn: Bool { user != nil }

    func appear() {
        if let raw = UserDefaults.standard.string(forKey: "nablan.section"),
           let saved = ConsoleSection(rawValue: raw) {
            section = saved
        }
        Task { await refreshAll() }
    }

    func open(_ section: ConsoleSection) {
        self.section = section
        selectedEntry = nil
        UserDefaults.standard.set(section.rawValue, forKey: "nablan.section")
        if section == .mailbox, signedIn {
            Task { await loadMailbox() }
        }
    }

    func refreshAll() async {
        banner = nil
        async let me: Void = refreshSession()
        async let news: Void = loadNews()
        async let art: Void = loadFeatured()
        async let co: Void = loadCocreation()
        _ = await (me, news, art, co)
        if signedIn {
            await loadMailbox()
            startUnreadLoop()
        }
    }

    func refreshSession() async {
        do {
            let me: MeResponse = try await APIClient.shared.get("/api/me")
            user = me.user
            if user == nil {
                mailbox = nil
                unread = 0
            }
        } catch {
            banner = error.localizedDescription
        }
    }

    func loadNews() async {
        do {
            let response: CompanyNews = try await APIClient.shared.get("/api/cocreation/company/news")
            news = response.published
        } catch {
            if news == nil { banner = error.localizedDescription }
        }
    }

    func loadFeatured() async {
        do {
            let response: FeaturedWork = try await APIClient.shared.get("/api/art/featured")
            featured = response.work
        } catch {
            featured = nil
        }
    }

    func loadCocreation() async {
        do {
            cocreation = try await APIClient.shared.get("/api/cocreation")
            cocreateMessage = nil
        } catch {
            cocreateMessage = error.localizedDescription
        }
    }

    func loadMailbox() async {
        guard signedIn else {
            mailbox = nil
            return
        }
        do {
            mailbox = try await APIClient.shared.get("/api/mailbox")
            mailMessage = nil
        } catch {
            mailMessage = error.localizedDescription
        }
    }

    func signIn(email: String, password: String, registering: Bool) async {
        busy = true
        accountMessage = nil
        defer { busy = false }
        let route = registering ? "/api/register" : "/api/login"
        do {
            let result: AuthResult = try await APIClient.shared.post(route, body: [
                "email": email,
                "password": password,
                "lang": "zh",
            ])
            try await absorb(result, fallbackEmail: email)
        } catch {
            accountMessage = error.localizedDescription
        }
    }

    func verify(code: String) async {
        guard let pendingChallenge else { return }
        busy = true
        accountMessage = nil
        defer { busy = false }
        do {
            let result: AuthResult = try await APIClient.shared.post("/api/verify", body: [
                "challenge": pendingChallenge,
                "code": code,
            ])
            try await absorb(result, fallbackEmail: pendingEmail ?? "")
        } catch {
            accountMessage = error.localizedDescription
        }
    }

    func resendCode() async {
        guard let pendingChallenge else { return }
        busy = true
        defer { busy = false }
        do {
            let result: AuthResult = try await APIClient.shared.post("/api/resend", body: [
                "challenge": pendingChallenge,
            ])
            if let challenge = result.challenge { self.pendingChallenge = challenge }
            if let seconds = result.resendAfter {
                resendAt = Date().addingTimeInterval(TimeInterval(seconds))
            }
            accountMessage = "验证码已重新发送。"
        } catch {
            accountMessage = error.localizedDescription
        }
    }

    func signOut() async {
        busy = true
        defer { busy = false }
        do {
            let _: DiscardBody = try await APIClient.shared.post("/api/logout", body: [:])
        } catch {
            accountMessage = error.localizedDescription
        }
        user = nil
        mailbox = nil
        unread = 0
        pendingChallenge = nil
        await loadCocreation()
    }

    func applyCocreation(reason: String) async {
        guard let version = cocreation?.agreementVersion else { return }
        busy = true
        cocreateMessage = nil
        defer { busy = false }
        do {
            cocreation = try await APIClient.shared.post("/api/cocreation/apply", body: [
                "accepted": true,
                "reason": reason,
                "agreementVersion": version,
            ])
            cocreateMessage = "已保存。"
        } catch {
            cocreateMessage = error.localizedDescription
        }
    }

    func sendMail(title: String, body: String) async {
        busy = true
        mailMessage = nil
        defer { busy = false }
        do {
            let _: DiscardBody = try await APIClient.shared.post("/api/mailbox/send", body: [
                "title": title,
                "body": body,
            ])
            mailMessage = "已发送"
            await loadMailbox()
        } catch {
            mailMessage = error.localizedDescription
        }
    }

    func markRead(id: Int) async {
        do {
            let _: DiscardBody = try await APIClient.shared.post("/api/mailbox/read", body: ["id": id])
            await loadMailbox()
            await refreshUnread()
        } catch {
            mailMessage = error.localizedDescription
        }
    }

    func openSite(_ path: String) {
        NSWorkspace.shared.open(SiteCatalog.url(for: path))
    }

    private func absorb(_ result: AuthResult, fallbackEmail: String) async throws {
        if result.verificationRequired == true, let challenge = result.challenge {
            pendingChallenge = challenge
            pendingEmail = result.email ?? fallbackEmail
            if let seconds = result.resendAfter {
                resendAt = Date().addingTimeInterval(TimeInterval(seconds))
            }
            accountMessage = "验证码已发到 \(pendingEmail ?? "QQ 邮箱")。请输入 8 位数字。"
            return
        }
        pendingChallenge = nil
        if let user = result.user {
            self.user = user
            accountMessage = nil
            await loadCocreation()
            await loadMailbox()
            startUnreadLoop()
            return
        }
        let me: MeResponse = try await APIClient.shared.get("/api/me")
        user = me.user
        if user != nil {
            await loadCocreation()
            await loadMailbox()
            startUnreadLoop()
        }
    }

    private func startUnreadLoop() {
        unreadTask?.cancel()
        unreadTask = Task { [weak self] in
            while !Task.isCancelled {
                await self?.refreshUnread()
                try? await Task.sleep(for: .seconds(45))
            }
        }
    }

    private func refreshUnread() async {
        guard signedIn else { return }
        do {
            let status: UnreadStatus = try await APIClient.shared.get("/api/mailbox/status")
            unread = status.unread ?? 0
        } catch {
            unread = 0
        }
    }
}

extension Date {
    var nablanStamp: String {
        let formatter = DateFormatter()
        formatter.locale = Locale(identifier: "zh_CN")
        formatter.dateStyle = .medium
        formatter.timeStyle = .short
        return formatter.string(from: self)
    }
}

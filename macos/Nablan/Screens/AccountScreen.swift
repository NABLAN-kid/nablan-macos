import SwiftUI

struct AccountScreen: View {
    @Environment(ConsoleStore.self) private var store
    @State private var registering = false
    @State private var email = ""
    @State private var password = ""
    @State private var confirm = ""
    @State private var code = ""

    var body: some View {
        VStack(alignment: .leading, spacing: 18) {
            SectionTitle(
                kicker: "账号",
                title: store.signedIn ? "我的账号" : (registering ? "注册账号" : "登录"),
                detail: store.signedIn
                    ? "会话保存在这台 Mac 的官网 Cookie 里，和 Safari 不共用。"
                    : "使用 QQ 邮箱和密码。请求发往官网 /api/login 与 /api/register，不另建账号库。"
            )

            if let user = store.user {
                VStack(alignment: .leading, spacing: 8) {
                    Text("已验证的 QQ 邮箱")
                        .font(.system(size: 13))
                        .foregroundStyle(Paper.muted)
                    Text(user.email)
                        .font(.system(size: 18))
                        .textSelection(.enabled)
                    if !user.id.isEmpty {
                        Text("账号 #\(user.id)")
                            .font(.system(size: 13))
                            .foregroundStyle(Paper.muted)
                    }
                }
                .padding(18)
                .frame(maxWidth: 460, alignment: .leading)
                .background(Color.white)
                .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
                Button(store.busy ? "正在退出…" : "退出登录") {
                    Task { await store.signOut() }
                }
                .buttonStyle(LineButton())
                .disabled(store.busy)
            } else if store.pendingChallenge != nil {
                PaperField(label: "邮箱验证码", text: $code)
                    .frame(maxWidth: 320)
                HStack(spacing: 10) {
                    Button(store.busy ? "正在验证…" : "验证") {
                        Task { await store.verify(code: code) }
                    }
                    .buttonStyle(FillButton())
                    .disabled(store.busy || code.count < 8)
                    Button("重新发送验证码") { Task { await store.resendCode() } }
                        .buttonStyle(LineButton())
                        .disabled(store.busy)
                }
            } else {
                Picker("方式", selection: $registering) {
                    Text("登录").tag(false)
                    Text("注册账号").tag(true)
                }
                .pickerStyle(.segmented)
                .frame(maxWidth: 280)
                PaperField(label: "QQ 邮箱", text: $email)
                    .frame(maxWidth: 420)
                PaperField(label: "密码", text: $password, secure: true)
                    .frame(maxWidth: 420)
                if registering {
                    PaperField(label: "确认密码", text: $confirm, secure: true)
                        .frame(maxWidth: 420)
                    Text("至少 12 个字符，请使用独立的网站密码。")
                        .font(.system(size: 13))
                        .foregroundStyle(Paper.muted)
                }
                Button(store.busy ? "正在提交…" : (registering ? "注册账号" : "登录")) {
                    guard !registering || password == confirm else {
                        store.accountMessage = "两次密码不一致，请重新输入。"
                        return
                    }
                    Task { await store.signIn(email: email, password: password, registering: registering) }
                }
                .buttonStyle(FillButton())
                .disabled(store.busy || !email.contains("@qq.com") || password.isEmpty)
                Text("邮箱用于验证和登录。注册账号后，游戏仍需好友邀请。")
                    .font(.system(size: 13))
                    .foregroundStyle(Paper.muted)
                    .frame(maxWidth: 460, alignment: .leading)
            }

            if let message = store.accountMessage {
                Text(message)
                    .font(.system(size: 14))
                    .foregroundStyle(Paper.ink)
                    .frame(maxWidth: 460, alignment: .leading)
            }
        }
    }
}

struct AboutNablan: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack(spacing: 16) {
                Image("Mark")
                    .resizable()
                    .frame(width: 72, height: 72)
                VStack(alignment: .leading, spacing: 2) {
                    Text("纳布兰").font(Paper.serif(32))
                    Text("NABLAN")
                        .font(.system(size: 12, weight: .semibold))
                        .tracking(2)
                        .foregroundStyle(Paper.muted)
                }
            }
            Text("探索数字世界与真实生活的连接。")
                .font(.system(size: 16))
            Text("网站全生态功能控制台。所有者 丰玮 郑。")
                .font(.system(size: 14))
                .foregroundStyle(Paper.muted)
            Text("版本 1.0.0 (2)")
                .font(.system(size: 13))
                .foregroundStyle(Paper.muted)
            Text("© 2026 NABLAN")
                .font(.system(size: 12))
                .foregroundStyle(Paper.muted)
        }
        .padding(28)
        .frame(width: 420, alignment: .leading)
        .background(Paper.stage)
    }
}

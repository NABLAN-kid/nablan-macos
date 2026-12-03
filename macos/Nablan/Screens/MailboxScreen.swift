import SwiftUI

struct MailboxScreen: View {
    @Environment(ConsoleStore.self) private var store
    @State private var tab = "inbox"
    @State private var title = ""
    @State private var bodyText = ""

    var body: some View {
        VStack(alignment: .leading, spacing: 18) {
            SectionTitle(kicker: "邮筒", title: "邮筒", detail: signedDetail)
            if !store.signedIn {
                guest
            } else if let box = store.mailbox {
                Picker("分栏", selection: $tab) {
                    Text("收件").tag("inbox")
                    Text("发信").tag("compose")
                    Text("已发送").tag("sent")
                    if box.owner { Text("站务").tag("owner") }
                }
                .pickerStyle(.segmented)
                .frame(maxWidth: 420)

                if tab == "compose" {
                    compose
                } else {
                    let letters = letters(in: box)
                    if letters.isEmpty {
                        Text("暂无消息").foregroundStyle(Paper.muted)
                    } else {
                        ForEach(letters) { letter in
                            letterRow(letter)
                        }
                    }
                }
            } else {
                Text(store.mailMessage ?? "正在连接…")
                    .foregroundStyle(Paper.muted)
                Button("重试") { Task { await store.loadMailbox() } }
                    .buttonStyle(LineButton())
            }
            if let message = store.mailMessage, store.mailbox != nil {
                Text(message).font(.system(size: 14))
            }
        }
    }

    private var signedDetail: String {
        store.signedIn ? "收件、发信和已发送来自官网邮筒接口。" : "登录后使用邮筒。"
    }

    private var guest: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("请先登录官网账号")
                .font(.system(size: 16))
            Button("前往账号") { store.open(.account) }
                .buttonStyle(FillButton())
        }
        .padding(18)
        .background(Color.white)
        .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
    }

    private var compose: some View {
        VStack(alignment: .leading, spacing: 10) {
            PaperField(label: "标题", text: $title)
            Text("消息")
                .font(.system(size: 13))
                .foregroundStyle(Paper.muted)
            TextEditor(text: $bodyText)
                .font(.system(size: 15))
                .frame(minHeight: 140)
                .padding(8)
                .background(Paper.quiet)
                .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
            Button(store.busy ? "正在发送…" : "发送") {
                let currentTitle = title
                let currentBody = bodyText
                Task {
                    await store.sendMail(title: currentTitle, body: currentBody)
                    if store.mailMessage == "已发送" {
                        title = ""
                        bodyText = ""
                        tab = "sent"
                    }
                }
            }
            .buttonStyle(FillButton())
            .disabled(store.busy || title.trimmingCharacters(in: .whitespaces).isEmpty || bodyText.trimmingCharacters(in: .whitespaces).isEmpty)
        }
        .frame(maxWidth: 560, alignment: .leading)
    }

    private func letters(in box: MailboxBox) -> [Letter] {
        switch tab {
        case "sent": box.sent
        case "owner": box.received ?? []
        default: box.inbox
        }
    }

    private func letterRow(_ letter: Letter) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                Text((letter.unread == true ? "● " : "") + letter.title)
                    .font(.system(size: 16, weight: .semibold))
                Spacer()
                Text(letter.createdDate.nablanStamp)
                    .font(.system(size: 12))
                    .foregroundStyle(Paper.muted)
            }
            if tab == "owner", let userID = letter.user_id {
                Text("账号 #\(userID)")
                    .font(.system(size: 12))
                    .foregroundStyle(Paper.muted)
            }
            Text(letter.body)
                .font(.system(size: 14))
                .fixedSize(horizontal: false, vertical: true)
            if tab == "inbox", letter.unread == true {
                Button("标为已读") { Task { await store.markRead(id: letter.id) } }
                    .buttonStyle(LineButton())
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color.white)
        .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
    }
}

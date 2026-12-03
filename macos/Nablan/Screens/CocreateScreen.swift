import SwiftUI

struct CocreateScreen: View {
    @Environment(ConsoleStore.self) private var store
    @State private var reason = ""

    var body: some View {
        VStack(alignment: .leading, spacing: 22) {
            SectionTitle(
                kicker: "共创",
                title: "组织协议",
                detail: "加入共创需使用官网账号提出申请，经站主审核同意后才可访问开发工具和虚拟公司。当前仅开放加入申请与占位入口。具体合作内容、权责及工具使用规则待站主后续提供。"
            )

            if let state = store.cocreation {
                VStack(alignment: .leading, spacing: 12) {
                    StatusLine(text: state.toolsUnlocked ? "已开放" : "锁定")
                    Text(state.statusLine)
                        .font(.system(size: 16))
                    if let version = state.agreementVersion {
                        Text("协议版本 \(version)")
                            .font(.system(size: 13))
                            .foregroundStyle(Paper.muted)
                    }
                    if let note = state.application?.reviewNote, !note.isEmpty {
                        Text("审核说明：\(note)")
                            .font(.system(size: 14))
                    }
                }
                .padding(18)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Color.white)
                .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))

                gate(name: "开发工具", path: "/co-create/tools/", unlocked: state.toolsUnlocked)
                gate(name: "虚拟公司", path: "/co-create/company/", unlocked: state.toolsUnlocked)

                if state.ownerConfigured, ["none", "rejected"].contains(state.status) {
                    VStack(alignment: .leading, spacing: 10) {
                        Text("申请说明（选填，最多 1000 字）")
                            .font(.system(size: 13))
                            .foregroundStyle(Paper.muted)
                        TextEditor(text: $reason)
                            .font(.system(size: 15))
                            .frame(minHeight: 90)
                            .padding(8)
                            .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
                        Button(store.busy ? "正在提交…" : "申请加入共创") {
                            Task { await store.applyCocreation(reason: String(reason.prefix(1000))) }
                        }
                        .buttonStyle(FillButton())
                        .disabled(store.busy)
                    }
                    .frame(maxWidth: 560, alignment: .leading)
                }
            } else {
                Text(store.cocreateMessage ?? "正在读取申请状态…")
                    .foregroundStyle(Paper.muted)
            }

            if let message = store.cocreateMessage {
                Text(message).font(.system(size: 14))
            }

            if let news = store.news {
                VStack(alignment: .leading, spacing: 8) {
                    Text("官网新闻")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(Paper.muted)
                    Text(news.title).font(Paper.serif(28))
                    Text(news.text)
                        .font(.system(size: 15))
                        .lineSpacing(4)
                        .fixedSize(horizontal: false, vertical: true)
                }
                .padding(18)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(Color.white)
                .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
            }
        }
    }

    private func gate(name: String, path: String, unlocked: Bool) -> some View {
        HStack {
            VStack(alignment: .leading, spacing: 6) {
                Text(name).font(.system(size: 18, weight: .semibold))
                Text(unlocked ? "已向当前账号开放" : "锁定。仅向经站主批准的共创成员开放。")
                    .font(.system(size: 13))
                    .foregroundStyle(Paper.muted)
            }
            Spacer()
            if unlocked {
                Button("在浏览器中打开") { store.openSite(path) }
                    .buttonStyle(LineButton())
            } else {
                StatusLine(text: "锁定")
            }
        }
        .padding(16)
        .background(Color.white)
        .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
    }
}

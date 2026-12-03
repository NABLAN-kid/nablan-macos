import SwiftUI

struct CatalogScreen: View {
    @Environment(ConsoleStore.self) private var store
    let title: String
    let detail: String
    let entries: [CatalogEntry]
    var showsHeading = true

    var body: some View {
        if let entry = store.selectedEntry, entries.contains(entry) {
            entryDetail(entry)
        } else {
            VStack(alignment: .leading, spacing: 22) {
                if showsHeading {
                    SectionTitle(kicker: "NABLAN", title: title, detail: detail)
                }
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 240), spacing: 12)], alignment: .leading, spacing: 12) {
                    ForEach(entries) { entry in
                        Button {
                            store.selectedEntry = entry
                        } label: {
                            VStack(alignment: .leading, spacing: 10) {
                                StatusLine(text: entry.status)
                                Text(entry.name)
                                    .font(Paper.serif(26))
                                    .foregroundStyle(Paper.ink)
                                Text(entry.summary)
                                    .font(.system(size: 14))
                                    .foregroundStyle(Paper.muted)
                                    .lineLimit(3)
                                    .multilineTextAlignment(.leading)
                            }
                            .padding(18)
                            .frame(maxWidth: .infinity, minHeight: 160, alignment: .topLeading)
                            .background(Color.white)
                            .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
    }

    private func entryDetail(_ entry: CatalogEntry) -> some View {
        VStack(alignment: .leading, spacing: 18) {
            Button("返回\(title)") { store.selectedEntry = nil }
                .buttonStyle(.plain)
                .font(.system(size: 13, weight: .medium))
                .foregroundStyle(Paper.muted)
            StatusLine(text: entry.status)
            SectionTitle(kicker: entry.group, title: entry.name, detail: entry.summary)
            Text(entry.sitePath)
                .font(.system(size: 13, design: .monospaced))
                .foregroundStyle(Paper.muted)
            Button("在浏览器中打开官网页面") { store.openSite(entry.sitePath) }
                .buttonStyle(LineButton())
            Text("这一页是控制台里的登记。浏览器只在你按下上面的按钮后才打开，窗口本身不加载该网页。")
                .font(.system(size: 13))
                .foregroundStyle(Paper.muted)
                .frame(maxWidth: 520, alignment: .leading)
        }
    }
}

struct ResourcesScreen: View {
    @Environment(ConsoleStore.self) private var store

    var body: some View {
        VStack(alignment: .leading, spacing: 22) {
            if store.selectedEntry == nil {
                SectionTitle(kicker: "NABLAN", title: "资源", detail: "四个预留入口仍未接入功能。thyself 与 hocyn 在「区块链」。文艺培养皿下方显示官网展厅当前公开的首页展品。")
                if let work = store.featured {
                    VStack(alignment: .leading, spacing: 8) {
                        Text("当前首页展品")
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundStyle(Paper.muted)
                        Text(work.title)
                            .font(Paper.serif(28))
                        Text(work.text)
                            .font(.system(size: 15))
                    }
                    .padding(18)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .background(Color.white)
                    .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
                }
            }
            CatalogScreen(title: "资源", detail: "预留入口。", entries: SiteCatalog.resources, showsHeading: false)
        }
    }
}

struct SupportScreen: View {
    var body: some View {
        VStack(alignment: .leading, spacing: 18) {
            SectionTitle(
                kicker: "志愿",
                title: "捐款",
                detail: "支持 NABLAN 网站运行。官网对话框的说明是：收款码待配置，暂未开放收款。"
            )
            VStack(alignment: .leading, spacing: 10) {
                Text("控制台不经手收款，也不保存收款码。微信 / 支付宝是否开放，以官网自己的志愿对话框为准。")
                    .font(.system(size: 15))
                    .foregroundStyle(Paper.ink)
                Text("这里不创建支付订单，也不接入新的付款服务。")
                    .font(.system(size: 14))
                    .foregroundStyle(Paper.muted)
            }
            .padding(18)
            .frame(maxWidth: 640, alignment: .leading)
            .background(Color.white)
            .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
        }
    }
}

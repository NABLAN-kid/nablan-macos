import AppKit
import SwiftUI

struct ConsoleShell: View {
    @Environment(ConsoleStore.self) private var store
    @Environment(\.openWindow) private var openWindow

    var body: some View {
        HStack(spacing: 0) {
            sidebar
            detail
                .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
        .background(Paper.stage)
        .frame(minWidth: 1080, minHeight: 680)
        .ignoresSafeArea()
        .background(WindowChrome())
        .onAppear { store.appear() }
        .onReceive(NotificationCenter.default.publisher(for: .nablanShowAbout)) { _ in
            openWindow(id: "about")
        }
    }

    private var sidebar: some View {
        VStack(alignment: .leading, spacing: 0) {
            HStack(spacing: 10) {
                Image("Mark")
                    .resizable()
                    .interpolation(.high)
                    .frame(width: 36, height: 36)
                VStack(alignment: .leading, spacing: 0) {
                    Text("纳布兰")
                        .font(.system(size: 15, weight: .semibold))
                    Text("控制台")
                        .font(.system(size: 11))
                        .foregroundStyle(Paper.muted)
                }
            }
            .padding(.leading, 72)
            .padding(.trailing, 16)
            .padding(.top, 18)
            .padding(.bottom, 18)

            ForEach(ConsoleSection.allCases) { section in
                Button {
                    store.open(section)
                } label: {
                    HStack {
                        Text(section.title)
                            .font(.system(size: 15, weight: .medium))
                        Spacer()
                        if section == .mailbox, store.unread > 0 {
                            Text("\(store.unread)")
                                .font(.system(size: 11, weight: .semibold))
                                .foregroundStyle(store.section == section ? Paper.intro : Color.white)
                                .padding(.horizontal, 6)
                                .padding(.vertical, 2)
                                .background(store.section == section ? Color.white : Paper.intro)
                        }
                    }
                    .padding(.horizontal, 16)
                    .frame(height: 40)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .foregroundStyle(store.section == section ? Color.white : Paper.ink)
                    .background(store.section == section ? Paper.intro : Color.clear)
                }
                .buttonStyle(.plain)
            }

            Spacer()

            VStack(alignment: .leading, spacing: 4) {
                Text(store.signedIn ? (store.user?.email ?? "已登录") : "未登录")
                    .font(.system(size: 12))
                    .lineLimit(1)
                Text("www.thyself.org.cn")
                    .font(.system(size: 11))
                    .foregroundStyle(Paper.muted)
            }
            .padding(16)
        }
        .frame(width: 232)
        .background(Paper.quiet)
        .overlay(alignment: .trailing) { Rectangle().fill(Paper.line).frame(width: 1) }
    }

    @ViewBuilder
    private var detail: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 22) {
                if let banner = store.banner {
                    Text(banner)
                        .font(.system(size: 13))
                        .foregroundStyle(Paper.ink)
                        .padding(12)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .background(Color.white)
                        .overlay(Rectangle().strokeBorder(Paper.line, lineWidth: 1))
                }
                switch store.section {
                case .overview: OverviewScreen()
                case .products: CatalogScreen(title: "产品", detail: "官网产品与仓库条目。状态按站点公开说明登记，不另造运营数据。", entries: SiteCatalog.products)
                case .repository: CatalogScreen(title: "仓库", detail: "项目清单、资料路径和数据遗产。", entries: SiteCatalog.repository)
                case .blockchain: CatalogScreen(title: "区块链", detail: "thyself 与 hocyn。使用前需要官网账号，控制台不打开内嵌工作台。", entries: SiteCatalog.blockchain)
                case .resources: ResourcesScreen()
                case .support: SupportScreen()
                case .cocreate: CocreateScreen()
                case .mailbox: MailboxScreen()
                case .account: AccountScreen()
                }
            }
            .padding(32)
            .frame(maxWidth: 980, alignment: .leading)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .background(Paper.stage)
    }
}

struct WindowChrome: NSViewRepresentable {
    func makeNSView(context: Context) -> NSView {
        let view = NSView()
        DispatchQueue.main.async { Self.style(view.window) }
        return view
    }

    func updateNSView(_ nsView: NSView, context: Context) {
        DispatchQueue.main.async { Self.style(nsView.window) }
    }

    private static func style(_ window: NSWindow?) {
        guard let window else { return }
        window.title = "纳布兰"
        window.titleVisibility = .hidden
        window.titlebarAppearsTransparent = true
        window.titlebarSeparatorStyle = .none
        window.styleMask.insert(.fullSizeContentView)
        window.backgroundColor = NSColor(srgbRed: 242 / 255, green: 239 / 255, blue: 230 / 255, alpha: 1)
        window.isMovableByWindowBackground = true
        window.tabbingMode = .disallowed
    }
}

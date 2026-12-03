import SwiftUI

struct ConsoleCommands: Commands {
    let store: ConsoleStore

    var body: some Commands {
        CommandGroup(replacing: .appInfo) {
            Button("关于纳布兰") {
                NotificationCenter.default.post(name: .nablanShowAbout, object: nil)
            }
        }
        CommandGroup(replacing: .newItem) {
            Button("刷新官网数据") { Task { await store.refreshAll() } }
                .keyboardShortcut("r", modifiers: .command)
        }
        CommandMenu("查看") {
            ForEach(ConsoleSection.allCases) { section in
                Button(section.title) { store.open(section) }
            }
        }
        CommandGroup(replacing: .help) {
            Button("关于这台控制台") {
                NotificationCenter.default.post(name: .nablanShowAbout, object: nil)
            }
        }
    }
}

extension Notification.Name {
    static let nablanShowAbout = Notification.Name("nablan.showAbout")
}

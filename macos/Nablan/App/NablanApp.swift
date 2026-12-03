import SwiftUI

@main
struct NablanApp: App {
    @NSApplicationDelegateAdaptor(AppDelegate.self) private var appDelegate
    @State private var store = ConsoleStore()

    var body: some Scene {
        Window("纳布兰", id: "main") {
            ConsoleShell()
                .environment(store)
        }
        .defaultSize(width: 1280, height: 820)
        .windowResizability(.contentMinSize)
        .commands { ConsoleCommands(store: store) }

        Window("关于纳布兰", id: "about") {
            AboutNablan()
        }
        .defaultSize(width: 420, height: 360)
        .windowResizability(.contentSize)
    }
}

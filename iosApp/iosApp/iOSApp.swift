import SwiftUI
import WidgetKit
import ComposeApp

@main
struct iOSApp: App {
    init() {
        MainViewControllerKt.startReminders()
    }

    var body: some Scene {
        WindowGroup {
            ComposeView()
                .ignoresSafeArea()
        }
    }
}

struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController(reloadWidgets: {
            WidgetCenter.shared.reloadAllTimelines()
        })
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

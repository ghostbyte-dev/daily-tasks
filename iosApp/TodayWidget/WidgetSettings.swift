import SwiftUI

/// The settings of the app. The keys and values are those of SettingsRepository.kt.
enum WidgetSettings {
    private static let defaults = UserDefaults(suiteName: TaskStore.appGroup)

    /// The colors to use while the system shows [colorScheme].
    static func theme(for colorScheme: ColorScheme) -> WidgetTheme {
        let isDark = switch defaults?.string(forKey: "theme_mode") {
        case "LIGHT": false
        case "DARK": true
        default: colorScheme == .dark
        }
        if defaults?.string(forKey: "colors") == "PINK" {
            return isDark ? .pinkDark : .pink
        }
        return isDark ? .dark : .light
    }

    /// Looks up a text in the language that the app was last shown in. See WidgetUpdater.kt.
    static func text(_ key: String, _ arguments: CVarArg...) -> String {
        let bundle = defaults?.string(forKey: "shown_language")
            .flatMap {
                Bundle.preferredLocalizations(from: Bundle.main.localizations, forPreferences: [$0])
                    .first
            }
            .flatMap { Bundle.main.path(forResource: $0, ofType: "lproj") }
            .flatMap(Bundle.init(path:)) ?? .main
        return String(
            format: bundle.localizedString(forKey: key, value: nil, table: nil),
            arguments: arguments
        )
    }
}

/// The colors of ColorSchemes.kt that the widget needs.
struct WidgetTheme {
    let background: Color
    let text: Color
    let mutedText: Color
    let primary: Color
    /// Green for everything that is done.
    let success: Color
    let checkboxBorder: Color
    let track: Color
    let divider: Color

    static let light = WidgetTheme(
        background: Color(hex: 0xF5F5F3),
        text: Color(hex: 0x1A1A1A),
        mutedText: Color(hex: 0x5C5C5C),
        primary: Color(hex: 0x1A1A1A),
        success: Color(hex: 0x2E7D32),
        checkboxBorder: Color(hex: 0x8A8A8A),
        track: Color(hex: 0xDDDDDB),
        divider: Color(hex: 0xCFCFCD)
    )

    static let dark = WidgetTheme(
        background: Color(hex: 0x121212),
        text: Color(hex: 0xEDEDED),
        mutedText: Color(hex: 0xA3A3A3),
        primary: Color(hex: 0xEDEDED),
        success: Color(hex: 0x81C784),
        checkboxBorder: Color(hex: 0x7A7A7A),
        track: Color(hex: 0x2A2A2A),
        divider: Color(hex: 0x333333)
    )

    static let pink = WidgetTheme(
        background: Color(hex: 0xFDF0F4),
        text: Color(hex: 0x7D1F42),
        mutedText: Color(hex: 0x804659),
        primary: Color(hex: 0xD93A70),
        success: Color(hex: 0x2E7D32),
        checkboxBorder: Color(hex: 0xAB687E),
        track: Color(hex: 0xE9B7CB),
        divider: Color(hex: 0xE4BCCB)
    )

    static let pinkDark = WidgetTheme(
        background: Color(hex: 0x1A1014),
        text: Color(hex: 0xFBE4EC),
        mutedText: Color(hex: 0xD9A9BA),
        primary: Color(hex: 0xFF8FB3),
        success: Color(hex: 0x81C784),
        checkboxBorder: Color(hex: 0xA2788A),
        track: Color(hex: 0x422A34),
        divider: Color(hex: 0x523540)
    )
}

private extension Color {
    init(hex: UInt32) {
        self.init(
            red: Double(hex >> 16 & 0xFF) / 255,
            green: Double(hex >> 8 & 0xFF) / 255,
            blue: Double(hex & 0xFF) / 255
        )
    }
}

import SwiftUI
import UIKit

nonisolated enum ThemePalette: String, CaseIterable, Identifiable {
    case forest, ocean, sunset, royal, slate, rose

    var id: String { rawValue }

    var label: String {
        switch self {
        case .forest: return "Forest"
        case .ocean: return "Ocean"
        case .sunset: return "Sunset"
        case .royal: return "Royal"
        case .slate: return "Slate"
        case .rose: return "Rose"
        }
    }

    var pine: Color {
        switch self {
        case .forest: return Color(red: 0.12, green: 0.28, blue: 0.20)
        case .ocean: return Color(red: 0.08, green: 0.22, blue: 0.36)
        case .sunset: return Color(red: 0.42, green: 0.16, blue: 0.14)
        case .royal: return Color(red: 0.20, green: 0.14, blue: 0.42)
        case .slate: return Color(red: 0.18, green: 0.22, blue: 0.26)
        case .rose: return Color(red: 0.38, green: 0.14, blue: 0.28)
        }
    }

    var pineLight: Color {
        switch self {
        case .forest: return Color(red: 0.18, green: 0.42, blue: 0.31)
        case .ocean: return Color(red: 0.14, green: 0.40, blue: 0.62)
        case .sunset: return Color(red: 0.86, green: 0.40, blue: 0.20)
        case .royal: return Color(red: 0.36, green: 0.28, blue: 0.70)
        case .slate: return Color(red: 0.32, green: 0.40, blue: 0.48)
        case .rose: return Color(red: 0.78, green: 0.28, blue: 0.48)
        }
    }

    var pineMuted: Color {
        switch self {
        case .forest: return Color(red: 0.25, green: 0.50, blue: 0.38)
        case .ocean: return Color(red: 0.30, green: 0.55, blue: 0.72)
        case .sunset: return Color(red: 0.92, green: 0.56, blue: 0.36)
        case .royal: return Color(red: 0.52, green: 0.44, blue: 0.82)
        case .slate: return Color(red: 0.46, green: 0.54, blue: 0.60)
        case .rose: return Color(red: 0.88, green: 0.46, blue: 0.62)
        }
    }

    var gold: Color {
        switch self {
        case .forest: return Color(red: 0.82, green: 0.69, blue: 0.44)
        case .ocean: return Color(red: 0.92, green: 0.74, blue: 0.36)
        case .sunset: return Color(red: 0.96, green: 0.78, blue: 0.32)
        case .royal: return Color(red: 0.92, green: 0.74, blue: 0.40)
        case .slate: return Color(red: 0.78, green: 0.66, blue: 0.42)
        case .rose: return Color(red: 0.96, green: 0.72, blue: 0.46)
        }
    }

    var earthBrown: Color {
        switch self {
        case .forest: return Color(red: 0.55, green: 0.42, blue: 0.32)
        case .ocean: return Color(red: 0.42, green: 0.40, blue: 0.46)
        case .sunset: return Color(red: 0.56, green: 0.34, blue: 0.24)
        case .royal: return Color(red: 0.40, green: 0.34, blue: 0.50)
        case .slate: return Color(red: 0.42, green: 0.42, blue: 0.46)
        case .rose: return Color(red: 0.50, green: 0.32, blue: 0.40)
        }
    }

    var deepTeal: Color {
        switch self {
        case .forest: return Color(red: 0.14, green: 0.36, blue: 0.38)
        case .ocean: return Color(red: 0.10, green: 0.34, blue: 0.46)
        case .sunset: return Color(red: 0.32, green: 0.20, blue: 0.24)
        case .royal: return Color(red: 0.18, green: 0.20, blue: 0.46)
        case .slate: return Color(red: 0.22, green: 0.30, blue: 0.36)
        case .rose: return Color(red: 0.34, green: 0.18, blue: 0.30)
        }
    }

    var sandstone: Color {
        switch self {
        case .forest: return Color(red: 0.85, green: 0.78, blue: 0.68)
        case .ocean: return Color(red: 0.82, green: 0.86, blue: 0.90)
        case .sunset: return Color(red: 0.96, green: 0.86, blue: 0.72)
        case .royal: return Color(red: 0.86, green: 0.82, blue: 0.94)
        case .slate: return Color(red: 0.84, green: 0.86, blue: 0.88)
        case .rose: return Color(red: 0.96, green: 0.84, blue: 0.88)
        }
    }

    var warmCream: Color {
        Color(red: 0.97, green: 0.95, blue: 0.91)
    }
}

/// Reads the currently selected theme palette from `UserDefaults`.
/// Defaults to `.forest` to preserve the original Pine Valley palette.
nonisolated func currentThemePalette() -> ThemePalette {
    if let raw = UserDefaults.standard.string(forKey: "themePalette"),
       let palette = ThemePalette(rawValue: raw) {
        return palette
    }
    return .forest
}

enum Theme {
    static var palette: ThemePalette { currentThemePalette() }

    static var pine: Color { palette.pine }
    static var pineLight: Color { palette.pineLight }
    static var pineMuted: Color { palette.pineMuted }
    static var warmCream: Color { palette.warmCream }
    static var gold: Color { palette.gold }
    static var earthBrown: Color { palette.earthBrown }
    static var deepTeal: Color { palette.deepTeal }
    static var sandstone: Color { palette.sandstone }

    // Sermon Notes brand colors — navy & gold, independent of the palette picker
    // so the notes archive keeps a consistent, print-like identity.
    static let navy = Color(red: 0.075, green: 0.11, blue: 0.20)
    static let navyDeep = Color(red: 0.05, green: 0.07, blue: 0.13)
    static let navyCard = Color(red: 0.11, green: 0.15, blue: 0.26)

    /// Adaptive ink for navy text sitting on system backgrounds (cards, lists):
    /// navy in light mode, warm parchment in dark mode so it stays readable.
    /// Use `navy` directly only on fixed surfaces like the gold badges or the
    /// navy hero gradients.
    static let navyText = Color(UIColor { trait in
        trait.userInterfaceStyle == .dark
            ? UIColor(red: 0.93, green: 0.90, blue: 0.84, alpha: 1)
            : UIColor(red: 0.075, green: 0.11, blue: 0.20, alpha: 1)
    })

    static let heroGradient = LinearGradient(
        stops: [
            .init(color: .clear, location: 0.3),
            .init(color: .black.opacity(0.85), location: 1.0)
        ],
        startPoint: .top,
        endPoint: .bottom
    )
}

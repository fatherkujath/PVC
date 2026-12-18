import SwiftUI

@main
struct PineValleyChurchAppApp: App {
    @State private var viewModel = ChurchDataViewModel()
    @Environment(\.scenePhase) private var scenePhase
    @AppStorage("appearanceMode") private var appearanceMode: AppearanceMode = .system
    @AppStorage("themePalette") private var themePalette: ThemePalette = .forest

    var body: some Scene {
        WindowGroup {
            ContentView()
                .environment(viewModel)
                .preferredColorScheme(appearanceMode.colorScheme)
                .id(themePalette)
                .task {
                    await viewModel.loadAllData()
                }
                .onChange(of: scenePhase) { _, phase in
                    // Refresh live data every time the app returns to the
                    // foreground so reopening shows fresh content.
                    guard phase == .active else { return }
                    Task { await viewModel.refreshAll(force: false) }
                }
        }
    }
}

nonisolated enum AppearanceMode: String, CaseIterable, Identifiable {
    case system, light, dark
    var id: String { rawValue }
    var label: String {
        switch self {
        case .system: return "System"
        case .light: return "Light"
        case .dark: return "Dark"
        }
    }
    var colorScheme: ColorScheme? {
        switch self {
        case .system: return nil
        case .light: return .light
        case .dark: return .dark
        }
    }
}

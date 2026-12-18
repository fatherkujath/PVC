import SwiftUI

struct ContentView: View {
    @State private var selectedTab: AppTab = .home

    var body: some View {
        TabView(selection: $selectedTab) {
            Tab("Home", systemImage: "house.fill", value: .home) {
                HomeView()
            }

            Tab("Bible", systemImage: "book.fill", value: .bible) {
                BibleView()
            }

            Tab("Give", systemImage: "heart.fill", value: .give) {
                GiveView()
            }

            Tab("Media", systemImage: "play.rectangle.fill", value: .media) {
                MediaView()
            }

            Tab("More", systemImage: "ellipsis.circle.fill", value: .more) {
                MoreView()
            }
        }
        .tint(Theme.pineLight)
    }
}

nonisolated enum AppTab: Hashable {
    case home, bible, give, media, more
}

import SwiftUI
import SafariServices
import WebKit

struct HomeView: View {
    @Environment(ChurchDataViewModel.self) private var viewModel
    @State private var showImNew: Bool = false
    @State private var showPrayerPraise: Bool = false
    @State private var showGive: Bool = false

    private var upcomingEvents: [ChurchEvent] {
        let now = Calendar.current.startOfDay(for: Date())
        return Array(viewModel.events.filter { $0.date >= now }.sorted { $0.date < $1.date }.prefix(3))
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 0) {
                    heroBanner
                    serviceTimesCard
                    quickActions
                    if viewModel.isLive {
                        watchLiveButton
                    }
                    upcomingEventsSection
                }
            }
            .refreshable {
                await viewModel.refreshAll()
            }
            .background(Color(.systemBackground))
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .principal) {
                    Image("PVCLogo")
                        .resizable()
                        .renderingMode(.template)
                        .aspectRatio(contentMode: .fit)
                        .frame(height: 40)
                        .foregroundStyle(Theme.pineLight)
                }
            }
            .imNewInfoDialog(isPresented: $showImNew)
            .prayerPraiseFlow(isPresented: $showPrayerPraise)
        }
    }

    private var heroBanner: some View {
        Color(white: 0.12)
            .frame(height: 360)
            .overlay {
                AsyncImage(url: URL(string: "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=900&h=600&fit=crop")) { phase in
                    if let image = phase.image {
                        image.resizable().aspectRatio(contentMode: .fill)
                    }
                }
                .allowsHitTesting(false)
            }
            .clipped()
            .overlay {
                Theme.heroGradient
            }
            .overlay(alignment: .bottomLeading) {
                VStack(alignment: .leading, spacing: 10) {
                    Text("Pine Valley Foursquare Church")
                        .font(.system(.largeTitle, design: .serif, weight: .bold))
                        .foregroundStyle(.white)

                    Text("Welcome Home")
                        .font(.system(.title2, design: .serif, weight: .bold))
                        .foregroundStyle(.white)

                    Text("Know God. Find Freedom.\nDiscover your Purpose. Make a Difference.")
                        .font(.subheadline)
                        .foregroundStyle(.white.opacity(0.85))
                        .lineSpacing(2)

                    Link(destination: URL(string: "http://maps.apple.com/?daddr=1328+County+Rd+501,Bayfield,CO+81122&dirflg=d")!) {
                        HStack(spacing: 5) {
                            Image(systemName: "mappin.and.ellipse")
                            Text("Pine Valley Church · Bayfield, CO")
                        }
                        .font(.caption)
                        .fontWeight(.semibold)
                        .foregroundStyle(Theme.gold)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(Color.white.opacity(0.15))
                        .clipShape(Capsule())
                    }
                }
                .padding(20)
            }
    }

    private var serviceTimesCard: some View {
        VStack(spacing: 14) {
            HStack(spacing: 14) {
                Image(systemName: "clock.fill")
                    .font(.title2)
                    .foregroundStyle(Theme.pineLight)

                VStack(alignment: .leading, spacing: 4) {
                    Text("Sunday Services")
                        .font(.headline)
                    Text("8:30 AM & 10:30 AM")
                        .font(.subheadline.weight(.semibold))
                        .foregroundStyle(Theme.pineLight)
                    Text("Adult Sunday School at 9:00 AM")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }
                Spacer()
            }

        }
        .padding(16)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 16))
        .padding(.horizontal, 20)
        .padding(.top, 20)
    }

    private var watchLiveButton: some View {
        Link(destination: liveURL) {
            HStack(spacing: 10) {
                Circle()
                    .fill(.red)
                    .frame(width: 8, height: 8)
                Image(systemName: "video.fill")
                    .font(.body.weight(.semibold))
                Text("Watch Live")
                    .font(.headline)
            }
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 14)
            .background(Theme.pineLight)
            .clipShape(.rect(cornerRadius: 14))
        }
        .padding(.horizontal, 20)
        .padding(.top, 14)
    }

    private var liveURL: URL {
        if let id = viewModel.liveStream?.id, let url = URL(string: "https://www.youtube.com/watch?v=\(id)") {
            return url
        }
        return URL(string: "https://www.youtube.com/@PineValleyChurch/live")!
    }

    private var quickActions: some View {
        VStack(spacing: 14) {
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 12), count: 4), spacing: 14) {
                Button { showImNew = true } label: {
                    QuickActionButton(icon: "hand.wave.fill", label: "I'm New")
                }
                NavigationLink(value: QuickNav.sermons) {
                    QuickActionButton(icon: "mic.fill", label: "Sermons")
                }
                NavigationLink(value: QuickNav.groups) {
                    QuickActionButton(icon: "person.3.fill", label: "Groups")
                }
                Button { showGive = true } label: {
                    QuickActionButton(icon: "heart.fill", label: "Give")
                }
            }
            GeometryReader { geo in
                let buttonWidth = (geo.size.width - 3 * 12) / 4
                HStack(spacing: 12) {
                    Spacer()
                    NavigationLink(value: QuickNav.events) {
                        QuickActionButton(icon: "calendar", label: "Events")
                    }
                    .frame(width: buttonWidth)
                    Button { showPrayerPraise = true } label: {
                        QuickActionButton(icon: "hands.sparkles.fill", label: "Prayer & Praise")
                    }
                    .frame(width: buttonWidth)
                    Spacer()
                }
            }
            .frame(height: 76)
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 20)
        .padding(.vertical, 20)
        .navigationDestination(for: QuickNav.self) { nav in
            switch nav {
            case .sermons: YouTubeAllSeriesView()
            case .prayer: PrayerView()
            case .groups: GroupsView()
            case .give: GiveView()
            case .events: EventsView()
            }
        }
        .sheet(isPresented: $showGive) {
            QuickGiveSheet(isPresented: $showGive)
        }
    }

    private var upcomingEventsSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Upcoming Events")
                .font(.title3.bold())
                .padding(.horizontal, 20)

            if viewModel.isLoadingEvents && upcomingEvents.isEmpty {
                HStack {
                    Spacer()
                    ProgressView()
                        .padding(.vertical, 32)
                    Spacer()
                }
            } else if upcomingEvents.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "calendar.badge.clock")
                        .font(.system(size: 28))
                        .foregroundStyle(.tertiary)
                    Text("No upcoming events")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 24)
            } else {
                ScrollView(.horizontal) {
                    HStack(spacing: 14) {
                        ForEach(upcomingEvents) { event in
                            NavigationLink(value: event) {
                                EventCardCompact(event: event)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .contentMargins(.horizontal, 20)
                .scrollIndicators(.hidden)
            }
        }
        .padding(.bottom, 32)
        .navigationDestination(for: ChurchEvent.self) { event in
            EventDetailView(event: event)
        }
    }
}

nonisolated enum QuickNav: Hashable {
    case sermons, prayer, groups, give, events
}

struct QuickGiveSheet: View {
    @Binding var isPresented: Bool
    @State private var isLoading: Bool = true

    private let givingURL = URL(string: "https://donate.overflow.co/pinevalleychurch/cash")!

    var body: some View {
        NavigationStack {
            ZStack {
                QuickGiveWebView(url: givingURL, isLoading: $isLoading)
                    .ignoresSafeArea(edges: .bottom)

                if isLoading {
                    VStack(spacing: 10) {
                        ProgressView()
                        Text("Loading secure giving…")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                }
            }
            .navigationTitle("Give")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Done") { isPresented = false }
                }
            }
        }
    }
}

private struct QuickGiveWebView: UIViewRepresentable {
    let url: URL
    @Binding var isLoading: Bool

    func makeCoordinator() -> Coordinator { Coordinator(self) }

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        config.allowsInlineMediaPlayback = true
        let webView = WKWebView(frame: .zero, configuration: config)
        webView.navigationDelegate = context.coordinator
        webView.scrollView.bounces = true
        webView.load(URLRequest(url: url))
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}

    final class Coordinator: NSObject, WKNavigationDelegate {
        let parent: QuickGiveWebView
        init(_ parent: QuickGiveWebView) { self.parent = parent }

        nonisolated func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) {
            Task { @MainActor in self.parent.isLoading = false }
        }

        nonisolated func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) {
            Task { @MainActor in self.parent.isLoading = false }
        }

        nonisolated func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) {
            Task { @MainActor in self.parent.isLoading = false }
        }
    }
}

struct SafariWebView: UIViewControllerRepresentable {
    let url: URL

    func makeUIViewController(context: Context) -> SFSafariViewController {
        SFSafariViewController(url: url)
    }

    func updateUIViewController(_ uiViewController: SFSafariViewController, context: Context) {}
}

struct QuickActionButton: View {
    let icon: String
    let label: String

    var body: some View {
        VStack(spacing: 8) {
            Image(systemName: icon)
                .font(.title2)
                .foregroundStyle(Theme.pineLight)
                .frame(width: 52, height: 52)
                .background(Theme.pineLight.opacity(0.12))
                .clipShape(Circle())

            Text(label)
                .font(.caption2.weight(.medium))
                .foregroundStyle(.primary)
                .multilineTextAlignment(.center)
                .lineLimit(2)
                .minimumScaleFactor(0.85)
        }
    }
}

struct EventCardCompact: View {
    let event: ChurchEvent

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            Color(.secondarySystemBackground)
                .frame(width: 220, height: 120)
                .overlay {
                    AsyncImage(url: URL(string: event.imageURL)) { phase in
                        if let image = phase.image {
                            image.resizable().aspectRatio(contentMode: .fill)
                        }
                    }
                    .allowsHitTesting(false)
                }
                .clipped()

            VStack(alignment: .leading, spacing: 4) {
                Text(event.category.rawValue.uppercased())
                    .font(.system(size: 10, weight: .bold))
                    .tracking(0.8)
                    .foregroundStyle(Theme.pineLight)

                Text(event.title)
                    .font(.subheadline.weight(.semibold))
                    .lineLimit(2)
                    .foregroundStyle(.primary)

                Text(event.date, format: .dateTime.weekday(.wide).month(.abbreviated).day())
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            .padding(12)
        }
        .frame(width: 220)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 14))
    }
}

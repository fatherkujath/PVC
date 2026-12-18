import SwiftUI

struct MediaView: View {
    @Environment(ChurchDataViewModel.self) private var viewModel
    @State private var countdownText: String = ""
    @State private var countdownTimer: Timer?
    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 24) {
                    if let error = viewModel.youtubeError {
                        youtubeErrorSection(error)
                    }

                    if viewModel.isLive, let live = viewModel.liveStream {
                        liveNowSection(live)
                    } else if let latest = viewModel.latestVideo {
                        featuredVideoSection(latest)
                    } else if viewModel.isLoadingYouTube {
                        ProgressView()
                            .frame(height: 220)
                            .frame(maxWidth: .infinity)
                    } else {
                        watchLiveFallback
                    }

                    if !viewModel.isLive {
                        countdownSection
                    }

                    sermonNotesButton

                    if !viewModel.youtubeVideos.isEmpty {
                        recentVideosSection
                    }

                    if !viewModel.youtubeSermonSeries.isEmpty {
                        youtubeSermonsSection
                    }

                    sermonArchiveButton
                }
                .padding(.bottom, 32)
            }
            .refreshable {
                await viewModel.fetchYouTubeVideos()
            }
            .background(Color(.systemBackground))
            .navigationTitle("Media")
            .navigationDestination(for: YouTubeVideo.self) { video in
                YouTubePlayerView(video: video)
            }
            .navigationDestination(for: YouTubeSermonSeries.self) { series in
                YouTubeSeriesDetailView(series: series)
            }
            .navigationDestination(for: MediaNav.self) { nav in
                switch nav {
                case .allSermons: YouTubeAllSeriesView()
                case .allVideos: AllVideosView()
                case .sermonNotes: SermonNotesView()
                }
            }
            .onAppear { startCountdown() }
            .onDisappear { stopCountdown() }
        }
    }

    private func liveNowSection(_ video: YouTubeVideo) -> some View {
        NavigationLink(value: video) {
            Color(white: 0.08)
                .frame(height: 220)
                .overlay {
                    AsyncImage(url: URL(string: video.thumbnailURL)) { phase in
                        if let image = phase.image {
                            image.resizable().aspectRatio(contentMode: .fill)
                        }
                    }
                    .allowsHitTesting(false)
                }
                .clipShape(.rect(cornerRadius: 16))
                .overlay {
                    Theme.heroGradient.clipShape(.rect(cornerRadius: 16))
                }
                .overlay(alignment: .topLeading) {
                    HStack(spacing: 6) {
                        Circle()
                            .fill(.red)
                            .frame(width: 8, height: 8)
                        Text("LIVE NOW")
                            .font(.caption2.weight(.heavy))
                            .tracking(1)
                    }
                    .foregroundStyle(.white)
                    .padding(.horizontal, 10)
                    .padding(.vertical, 6)
                    .background(.red)
                    .clipShape(Capsule())
                    .padding(12)
                }
                .overlay(alignment: .bottomLeading) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(video.title)
                            .font(.title3.bold())
                            .foregroundStyle(.white)
                            .lineLimit(2)
                        Text("Pine Valley Church")
                            .font(.caption)
                            .foregroundStyle(.white.opacity(0.8))
                    }
                    .padding(16)
                }
                .overlay(alignment: .center) {
                    Image(systemName: "play.circle.fill")
                        .font(.system(size: 56))
                        .foregroundStyle(.white.opacity(0.95))
                        .shadow(radius: 8)
                }
                .padding(.horizontal, 20)
        }
        .buttonStyle(.plain)
        .sensoryFeedback(.impact(flexibility: .solid), trigger: viewModel.isLive)
    }

    private func featuredVideoSection(_ video: YouTubeVideo) -> some View {
        NavigationLink(value: video) {
            Color(white: 0.08)
                .frame(height: 220)
                .overlay {
                    AsyncImage(url: URL(string: video.thumbnailURL)) { phase in
                        if let image = phase.image {
                            image.resizable().aspectRatio(contentMode: .fill)
                        }
                    }
                    .allowsHitTesting(false)
                }
                .clipShape(.rect(cornerRadius: 16))
                .overlay {
                    Theme.heroGradient.clipShape(.rect(cornerRadius: 16))
                }
                .overlay(alignment: .topLeading) {
                    Text("LATEST MESSAGE")
                        .font(.caption2.weight(.heavy))
                        .tracking(1)
                        .foregroundStyle(.white)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 6)
                        .background(.ultraThinMaterial)
                        .clipShape(Capsule())
                        .padding(12)
                }
                .overlay(alignment: .bottomLeading) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(video.title)
                            .font(.title3.bold())
                            .foregroundStyle(.white)
                            .lineLimit(2)
                        Text(video.publishedAt, format: .dateTime.month(.abbreviated).day().year())
                            .font(.caption)
                            .foregroundStyle(.white.opacity(0.8))
                    }
                    .padding(16)
                }
                .overlay(alignment: .center) {
                    Image(systemName: "play.circle.fill")
                        .font(.system(size: 56))
                        .foregroundStyle(.white.opacity(0.95))
                        .shadow(radius: 8)
                }
                .padding(.horizontal, 20)
        }
        .buttonStyle(.plain)
    }

    @State private var showFallbackPlayer: Bool = false

    private var watchLiveFallback: some View {
        Button {
            showFallbackPlayer = true
        } label: {
            Color(white: 0.12)
                .frame(height: 200)
                .overlay {
                    AsyncImage(url: URL(string: "https://images.unsplash.com/photo-1438232992991-995b7058bbb3?w=800&h=400&fit=crop")) { phase in
                        if let image = phase.image {
                            image.resizable().aspectRatio(contentMode: .fill)
                        }
                    }
                    .allowsHitTesting(false)
                }
                .clipShape(.rect(cornerRadius: 16))
                .overlay {
                    Theme.heroGradient.clipShape(.rect(cornerRadius: 16))
                }
                .overlay(alignment: .bottomLeading) {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("Watch Live")
                            .font(.title2.bold())
                            .foregroundStyle(.white)
                        Text("Sundays at 10:30 AM")
                            .font(.caption)
                            .foregroundStyle(.white.opacity(0.8))
                    }
                    .padding(16)
                }
                .overlay(alignment: .center) {
                    Image(systemName: "play.circle.fill")
                        .font(.system(size: 52))
                        .foregroundStyle(.white.opacity(0.9))
                        .shadow(radius: 8)
                }
                .padding(.horizontal, 20)
        }
        .buttonStyle(.plain)
        .sheet(isPresented: $showFallbackPlayer) {
            NavigationStack {
                InAppWebView(url: URL(string: "https://www.youtube.com/@PineValleyChurch/live")!)
                    .ignoresSafeArea(edges: .bottom)
                    .navigationTitle("Watch Live")
                    .navigationBarTitleDisplayMode(.inline)
                    .toolbar {
                        ToolbarItem(placement: .topBarLeading) {
                            Button("Done") { showFallbackPlayer = false }
                        }
                    }
            }
        }
    }

    private var countdownSection: some View {
        HStack(spacing: 10) {
            Image(systemName: "clock.fill")
                .font(.subheadline)
                .foregroundStyle(Theme.pineLight)

            VStack(alignment: .leading, spacing: 1) {
                Text("Next Service")
                    .font(.footnote.weight(.semibold))
                Text(viewModel.nextSundayDate, format: .dateTime.weekday(.wide).month(.abbreviated).day())
                    .font(.caption2)
                    .foregroundStyle(.secondary)
            }

            Spacer(minLength: 8)

            Text(countdownText)
                .font(.system(.callout, design: .rounded, weight: .bold))
                .foregroundStyle(Theme.pineLight)
                .contentTransition(.numericText())
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 12)
        .background(Theme.pineLight.opacity(0.08))
        .clipShape(.rect(cornerRadius: 14))
        .padding(.horizontal, 20)
    }

    private var recentVideosSection: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                Text("Recent Videos")
                    .font(.title3.bold())
                Spacer()
                if viewModel.youtubeVideos.count > 5 {
                    NavigationLink(value: MediaNav.allVideos) {
                        Text("See All")
                            .font(.subheadline.weight(.semibold))
                            .foregroundStyle(Theme.pineLight)
                    }
                }
            }
            .padding(.horizontal, 20)

            if viewModel.isLoadingYouTube && viewModel.youtubeVideos.isEmpty {
                HStack {
                    Spacer()
                    ProgressView()
                        .padding(.vertical, 32)
                    Spacer()
                }
            } else {
                ScrollView(.horizontal) {
                    HStack(spacing: 14) {
                        ForEach(Array(viewModel.youtubeVideos.dropFirst().prefix(8))) { video in
                            NavigationLink(value: video) {
                                videoCard(video)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .contentMargins(.horizontal, 20)
                .scrollIndicators(.hidden)
            }
        }
    }

    private func videoCard(_ video: YouTubeVideo) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            Color(.secondarySystemBackground)
                .frame(width: 260, height: 146)
                .overlay {
                    AsyncImage(url: URL(string: video.thumbnailURL)) { phase in
                        if let image = phase.image {
                            image.resizable().aspectRatio(contentMode: .fill)
                        }
                    }
                    .allowsHitTesting(false)
                }
                .clipped()
                .overlay(alignment: .center) {
                    Image(systemName: "play.circle.fill")
                        .font(.system(size: 40))
                        .foregroundStyle(.white.opacity(0.9))
                        .shadow(radius: 6)
                }

            VStack(alignment: .leading, spacing: 4) {
                Text(video.title)
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(.primary)
                    .lineLimit(2)
                Text(video.publishedAt, format: .dateTime.month(.abbreviated).day().year())
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            .padding(12)
        }
        .frame(width: 260)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 14))
    }

    private var youtubeSermonsSection: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                Text("Browse by Month")
                    .font(.title3.bold())
                Spacer()
                if viewModel.youtubeSermonSeries.count > 3 {
                    NavigationLink(value: MediaNav.allSermons) {
                        Text("See All")
                            .font(.subheadline.weight(.semibold))
                            .foregroundStyle(Theme.pineLight)
                    }
                }
            }
            .padding(.horizontal, 20)

            if viewModel.isLoadingYouTube && viewModel.youtubeVideos.isEmpty {
                HStack {
                    Spacer()
                    ProgressView()
                        .padding(.vertical, 32)
                    Spacer()
                }
            } else {
                ScrollView(.horizontal) {
                    HStack(spacing: 14) {
                        ForEach(viewModel.youtubeSermonSeries) { series in
                            NavigationLink(value: series) {
                                youtubeSeriesCard(series)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
                .contentMargins(.horizontal, 20)
                .scrollIndicators(.hidden)
            }
        }
    }

    private func youtubeSeriesCard(_ series: YouTubeSermonSeries) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            Color(.secondarySystemBackground)
                .frame(width: 260, height: 150)
                .overlay {
                    AsyncImage(url: URL(string: series.thumbnailURL)) { phase in
                        if let image = phase.image {
                            image.resizable().aspectRatio(contentMode: .fill)
                        }
                    }
                    .allowsHitTesting(false)
                }
                .clipped()

            VStack(alignment: .leading, spacing: 4) {
                Text(series.name)
                    .font(.headline)
                    .foregroundStyle(.primary)
                    .lineLimit(1)
                Text("\(series.videos.count) messages")
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            .padding(12)
        }
        .frame(width: 260)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 14))
    }

    private var sermonNotesButton: some View {
        NavigationLink(value: MediaNav.sermonNotes) {
            HStack(spacing: 14) {
                Image(systemName: "book.closed.fill")
                    .font(.title3)
                    .foregroundStyle(Theme.pineLight)
                    .frame(width: 44, height: 44)
                    .background(Theme.pineLight.opacity(0.12))
                    .clipShape(.rect(cornerRadius: 12))

                VStack(alignment: .leading, spacing: 2) {
                    Text("Sermon Notes")
                        .font(.headline)
                        .foregroundStyle(.primary)
                    Text("Take notes and revisit past messages")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                }

                Spacer()

                Image(systemName: "chevron.right")
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(.tertiary)
            }
            .padding(16)
            .background(Color(.secondarySystemBackground))
            .clipShape(.rect(cornerRadius: 16))
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 20)
    }

    private var sermonArchiveButton: some View {
        NavigationLink(value: MediaNav.allVideos) {
            HStack(spacing: 14) {
                Image(systemName: "books.vertical.fill")
                    .font(.title3)
                    .foregroundStyle(Theme.pineLight)
                    .frame(width: 44, height: 44)
                    .background(Theme.pineLight.opacity(0.12))
                    .clipShape(.rect(cornerRadius: 12))

                VStack(alignment: .leading, spacing: 2) {
                    Text("Sermon Archive")
                        .font(.headline)
                        .foregroundStyle(.primary)
                    Text("Browse all \(viewModel.youtubeVideos.count) messages")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                }

                Spacer()

                Image(systemName: "chevron.right")
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(.tertiary)
            }
            .padding(16)
            .background(Color(.secondarySystemBackground))
            .clipShape(.rect(cornerRadius: 16))
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 20)
    }

    private func youtubeErrorSection(_ error: String) -> some View {
        VStack(spacing: 12) {
            Image(systemName: "exclamationmark.triangle.fill")
                .font(.title2)
                .foregroundStyle(.orange)
            Text("Unable to load videos")
                .font(.subheadline.weight(.semibold))
            Text(error)
                .font(.caption)
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
            Button {
                Task { await viewModel.fetchYouTubeVideos() }
            } label: {
                Label("Retry", systemImage: "arrow.clockwise")
                    .font(.subheadline.weight(.semibold))
            }
            .buttonStyle(.borderedProminent)
            .tint(Theme.pineLight)
        }
        .frame(maxWidth: .infinity)
        .padding(20)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 16))
        .padding(.horizontal, 20)
    }

    private func startCountdown() {
        updateCountdown()
        countdownTimer = Timer.scheduledTimer(withTimeInterval: 1, repeats: true) { _ in
            Task { @MainActor in
                updateCountdown()
            }
        }
    }

    private func stopCountdown() {
        countdownTimer?.invalidate()
        countdownTimer = nil
    }

    private func updateCountdown() {
        let now = Date()
        let target = viewModel.nextSundayDate
        let diff = Calendar.current.dateComponents([.day, .hour, .minute, .second], from: now, to: target)

        let days = max(0, diff.day ?? 0)
        let hours = max(0, diff.hour ?? 0)
        let minutes = max(0, diff.minute ?? 0)
        let seconds = max(0, diff.second ?? 0)

        if days > 0 {
            withAnimation {
                countdownText = "\(days)d \(hours)h \(minutes)m \(seconds)s"
            }
        } else {
            withAnimation {
                countdownText = "\(hours)h \(minutes)m \(seconds)s"
            }
        }
    }
}

nonisolated enum MediaNav: Hashable {
    case allSermons
    case allVideos
    case sermonNotes
}

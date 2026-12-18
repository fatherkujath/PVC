import SwiftUI

struct YouTubeAllSeriesView: View {
    @Environment(ChurchDataViewModel.self) private var viewModel
    @State private var searchText: String = ""

    private var filteredSeries: [YouTubeSermonSeries] {
        if searchText.isEmpty { return viewModel.youtubeSermonSeries }
        return viewModel.youtubeSermonSeries.filter {
            $0.name.localizedStandardContains(searchText) ||
            $0.videos.contains { $0.title.localizedStandardContains(searchText) }
        }
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                if let latest = viewModel.youtubeSermonSeries.first?.videos.first {
                    NavigationLink(value: latest) {
                        Color(white: 0.12)
                            .frame(height: 240)
                            .overlay {
                                AsyncImage(url: URL(string: latest.thumbnailURL)) { phase in
                                    if let image = phase.image {
                                        image.resizable().aspectRatio(contentMode: .fill)
                                    }
                                }
                                .allowsHitTesting(false)
                            }
                            .clipShape(.rect(cornerRadius: 20))
                            .overlay {
                                LinearGradient(
                                    stops: [.init(color: .clear, location: 0.3), .init(color: .black.opacity(0.85), location: 1.0)],
                                    startPoint: .top, endPoint: .bottom
                                )
                                .clipShape(.rect(cornerRadius: 20))
                            }
                            .overlay(alignment: .bottomLeading) {
                                VStack(alignment: .leading, spacing: 6) {
                                    Text("LATEST MESSAGE")
                                        .font(.caption2.weight(.bold))
                                        .tracking(1.2)
                                        .foregroundStyle(Theme.gold)

                                    Text(latest.title)
                                        .font(.title2.bold())
                                        .foregroundStyle(.white)
                                        .lineLimit(2)

                                    Text(latest.publishedAt, format: .dateTime.month(.wide).day().year())
                                        .font(.caption)
                                        .foregroundStyle(.white.opacity(0.75))
                                }
                                .padding(20)
                            }
                            .padding(.horizontal, 20)
                    }
                    .buttonStyle(.plain)
                }

                VStack(alignment: .leading, spacing: 16) {
                    Text("Browse by Month")
                        .font(.title3.bold())
                        .padding(.horizontal, 20)

                    if viewModel.isLoadingYouTube && viewModel.youtubeVideos.isEmpty {
                        HStack {
                            Spacer()
                            ProgressView()
                                .padding(.vertical, 32)
                            Spacer()
                        }
                    } else {
                        ForEach(filteredSeries) { series in
                            NavigationLink(value: series) {
                                seriesRow(series)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
            }
            .padding(.bottom, 32)
        }
        .refreshable {
            await viewModel.fetchYouTubeVideos()
        }
        .background(Color(.systemBackground))
        .navigationTitle("Messages")
        .searchable(text: $searchText, prompt: "Search messages")
        .navigationDestination(for: YouTubeSermonSeries.self) { series in
            YouTubeSeriesDetailView(series: series)
        }
        .navigationDestination(for: YouTubeVideo.self) { video in
            YouTubePlayerView(video: video)
        }
    }

    private func seriesRow(_ s: YouTubeSermonSeries) -> some View {
        HStack(spacing: 14) {
            Color(.tertiarySystemBackground)
                .frame(width: 100, height: 68)
                .overlay {
                    AsyncImage(url: URL(string: s.thumbnailURL)) { phase in
                        if let image = phase.image {
                            image.resizable().aspectRatio(contentMode: .fill)
                        }
                    }
                    .allowsHitTesting(false)
                }
                .clipShape(.rect(cornerRadius: 10))

            VStack(alignment: .leading, spacing: 4) {
                Text(s.name)
                    .font(.headline)
                    .foregroundStyle(.primary)
                    .lineLimit(1)

                Text("\(s.videos.count) messages")
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }

            Spacer()

            Image(systemName: "chevron.right")
                .font(.caption.weight(.semibold))
                .foregroundStyle(.tertiary)
        }
        .padding(.horizontal, 20)
    }
}

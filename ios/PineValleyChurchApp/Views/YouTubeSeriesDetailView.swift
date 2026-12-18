import SwiftUI

struct YouTubeSeriesDetailView: View {
    let series: YouTubeSermonSeries

    var body: some View {
        ScrollView {
            VStack(spacing: 0) {
                Color(white: 0.12)
                    .frame(height: 260)
                    .overlay {
                        AsyncImage(url: URL(string: series.thumbnailURL)) { phase in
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
                        VStack(alignment: .leading, spacing: 6) {
                            Text(series.name)
                                .font(.title.bold())
                                .foregroundStyle(.white)
                            Text("\(series.videos.count) messages")
                                .font(.subheadline)
                                .foregroundStyle(.white.opacity(0.8))
                        }
                        .padding(20)
                    }

                VStack(spacing: 0) {
                    ForEach(Array(series.videos.enumerated()), id: \.element.id) { index, video in
                        NavigationLink(value: video) {
                            videoRow(video, number: index + 1)
                        }
                        .buttonStyle(.plain)

                        if index < series.videos.count - 1 {
                            Divider().padding(.leading, 68)
                        }
                    }
                }
                .padding(.vertical, 8)
            }
        }
        .navigationTitle(series.name)
        .navigationBarTitleDisplayMode(.inline)
        .navigationDestination(for: YouTubeVideo.self) { video in
            YouTubePlayerView(video: video)
        }
    }

    private func videoRow(_ video: YouTubeVideo, number: Int) -> some View {
        HStack(spacing: 14) {
            Text("\(number)")
                .font(.title3.weight(.bold))
                .foregroundStyle(Theme.pineLight)
                .frame(width: 36)

            VStack(alignment: .leading, spacing: 4) {
                Text(video.title)
                    .font(.headline)
                    .foregroundStyle(.primary)
                    .lineLimit(2)

                Text(video.publishedAt, format: .dateTime.month(.abbreviated).day().year())
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }

            Spacer()

            Image(systemName: "play.circle.fill")
                .font(.title2)
                .foregroundStyle(Theme.pineLight)
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 12)
    }
}

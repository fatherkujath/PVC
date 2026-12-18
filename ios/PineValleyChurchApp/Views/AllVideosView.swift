import SwiftUI

struct AllVideosView: View {
    @Environment(ChurchDataViewModel.self) private var viewModel

    var body: some View {
        ScrollView {
            LazyVStack(alignment: .leading, spacing: 16) {
                ForEach(viewModel.youtubeSermonSeries) { month in
                    Text(month.name)
                        .font(.title3.bold())
                        .padding(.top, month.id == viewModel.youtubeSermonSeries.first?.id ? 0 : 8)

                    ForEach(month.videos) { video in
                        NavigationLink(value: video) {
                            videoRow(video)
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
            .padding(20)
        }
        .background(Color(.systemBackground))
        .navigationTitle("Sermon Archive")
        .navigationBarTitleDisplayMode(.large)
        .navigationDestination(for: YouTubeVideo.self) { video in
            YouTubePlayerView(video: video)
        }
    }

    private func videoRow(_ video: YouTubeVideo) -> some View {
        HStack(spacing: 14) {
            Color(.secondarySystemBackground)
                .frame(width: 140, height: 80)
                .overlay {
                    AsyncImage(url: URL(string: video.thumbnailURL)) { phase in
                        if let image = phase.image {
                            image.resizable().aspectRatio(contentMode: .fill)
                        }
                    }
                    .allowsHitTesting(false)
                }
                .clipShape(.rect(cornerRadius: 10))
                .overlay(alignment: .center) {
                    Image(systemName: "play.circle.fill")
                        .font(.title2)
                        .foregroundStyle(.white.opacity(0.9))
                        .shadow(radius: 4)
                }

            VStack(alignment: .leading, spacing: 6) {
                Text(video.title)
                    .font(.subheadline.weight(.semibold))
                    .lineLimit(2)
                    .foregroundStyle(.primary)

                Text(video.publishedAt, format: .dateTime.month(.abbreviated).day().year())
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }

            Spacer(minLength: 0)
        }
        .contentShape(Rectangle())
    }
}

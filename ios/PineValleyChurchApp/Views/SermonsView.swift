import SwiftUI

struct SermonsView: View {
    @Environment(ChurchDataViewModel.self) private var viewModel
    @State private var searchText: String = ""

    private var filteredSeries: [SermonSeries] {
        if searchText.isEmpty { return viewModel.sermonSeries }
        return viewModel.sermonSeries.filter {
            $0.name.localizedStandardContains(searchText) ||
            $0.sermons.contains { $0.title.localizedStandardContains(searchText) || $0.speaker.localizedStandardContains(searchText) }
        }
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                featuredSeries

                VStack(alignment: .leading, spacing: 16) {
                    Text("All Series")
                        .font(.title3.bold())
                        .padding(.horizontal, 20)

                    if viewModel.isLoadingSermons && viewModel.sermonSeries.isEmpty {
                        HStack {
                            Spacer()
                            ProgressView()
                                .padding(.vertical, 32)
                            Spacer()
                        }
                    } else {
                        ForEach(filteredSeries) { s in
                            NavigationLink(value: s) {
                                seriesRow(s)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
            }
            .padding(.bottom, 32)
        }
        .refreshable {
            await viewModel.fetchSermons()
        }
        .background(Color(.systemBackground))
        .navigationTitle("Messages")
        .searchable(text: $searchText, prompt: "Search messages")
        .navigationDestination(for: SermonSeries.self) { s in
            SeriesDetailView(series: s)
        }
        .navigationDestination(for: Sermon.self) { sermon in
            SermonDetailView(sermon: sermon)
        }
    }

    private var featuredSeries: some View {
        Group {
            if let featured = viewModel.sermonSeries.first {
                NavigationLink(value: featured) {
                    Color(white: 0.12)
                        .frame(height: 240)
                        .overlay {
                            AsyncImage(url: URL(string: featured.imageURL)) { phase in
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
                                Text("CURRENT SERIES")
                                    .font(.caption2.weight(.bold))
                                    .tracking(1.2)
                                    .foregroundStyle(Theme.gold)

                                Text(featured.name)
                                    .font(.title.bold())
                                    .foregroundStyle(.white)

                                Text(featured.description)
                                    .font(.caption)
                                    .foregroundStyle(.white.opacity(0.75))
                                    .lineLimit(2)
                            }
                            .padding(20)
                        }
                        .padding(.horizontal, 20)
                }
                .buttonStyle(.plain)
            }
        }
    }

    private func seriesRow(_ s: SermonSeries) -> some View {
        HStack(spacing: 14) {
            Color(.tertiarySystemBackground)
                .frame(width: 100, height: 68)
                .overlay {
                    AsyncImage(url: URL(string: s.imageURL)) { phase in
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

                Text("\(s.sermons.count) messages")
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

import SwiftUI

struct SeriesDetailView: View {
    let series: SermonSeries

    var body: some View {
        ScrollView {
            VStack(spacing: 0) {
                Color(white: 0.12)
                    .frame(height: 260)
                    .overlay {
                        AsyncImage(url: URL(string: series.imageURL)) { phase in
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
                            Text(series.description)
                                .font(.subheadline)
                                .foregroundStyle(.white.opacity(0.8))
                                .lineLimit(3)
                        }
                        .padding(20)
                    }

                VStack(spacing: 0) {
                    ForEach(Array(series.sermons.enumerated()), id: \.element.id) { index, sermon in
                        NavigationLink(value: sermon) {
                            sermonRow(sermon, number: index + 1)
                        }
                        .buttonStyle(.plain)

                        if index < series.sermons.count - 1 {
                            Divider().padding(.leading, 68)
                        }
                    }
                }
                .padding(.vertical, 8)
            }
        }
        .navigationTitle(series.name)
        .navigationBarTitleDisplayMode(.inline)
    }

    private func sermonRow(_ sermon: Sermon, number: Int) -> some View {
        HStack(spacing: 14) {
            Text("\(number)")
                .font(.title3.weight(.bold))
                .foregroundStyle(Theme.pineLight)
                .frame(width: 36)

            VStack(alignment: .leading, spacing: 4) {
                Text(sermon.title)
                    .font(.headline)
                    .foregroundStyle(.primary)

                HStack(spacing: 8) {
                    Text(sermon.speaker)
                    Text("·")
                    Text(sermon.date, format: .dateTime.month(.abbreviated).day())
                    Text("·")
                    Text(sermon.duration)
                }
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

import SwiftUI

struct SermonDetailView: View {
    let sermon: Sermon
    @State private var isNotesExpanded: Bool = false
    @State private var noteText: String = ""

    var body: some View {
        ScrollView {
            VStack(spacing: 0) {
                Color(white: 0.12)
                    .frame(height: 240)
                    .overlay {
                        AsyncImage(url: URL(string: sermon.imageURL)) { phase in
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
                    .overlay(alignment: .center) {
                        Image(systemName: "play.circle.fill")
                            .font(.system(size: 64))
                            .foregroundStyle(.white.opacity(0.95))
                            .shadow(radius: 10)
                    }

                VStack(alignment: .leading, spacing: 16) {
                    Text(sermon.seriesName.uppercased())
                        .font(.caption.weight(.bold))
                        .tracking(1.2)
                        .foregroundStyle(Theme.pineLight)

                    Text(sermon.title)
                        .font(.title.bold())

                    HStack(spacing: 12) {
                        Label(sermon.speaker, systemImage: "person.fill")
                        Label(sermon.duration, systemImage: "clock.fill")
                    }
                    .font(.subheadline)
                    .foregroundStyle(.secondary)

                    Text(sermon.date, format: .dateTime.weekday(.wide).month(.wide).day().year())
                        .font(.caption)
                        .foregroundStyle(.tertiary)

                    Divider()

                    Text(sermon.description)
                        .font(.body)
                        .lineSpacing(4)

                    Divider()

                    actionButtons

                    notesSection
                }
                .padding(20)
            }
        }
        .navigationTitle(sermon.title)
        .navigationBarTitleDisplayMode(.inline)
    }

    private var actionButtons: some View {
        HStack(spacing: 12) {
            Button {
            } label: {
                Label("Watch", systemImage: "play.fill")
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Theme.pineLight)
                    .clipShape(.rect(cornerRadius: 12))
            }

            Button {
            } label: {
                Label("Share", systemImage: "square.and.arrow.up")
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(Theme.pineLight)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 14)
                    .background(Theme.pineLight.opacity(0.12))
                    .clipShape(.rect(cornerRadius: 12))
            }
        }
    }

    private var notesSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Button {
                withAnimation(.snappy) { isNotesExpanded.toggle() }
            } label: {
                HStack {
                    Label("Sermon Notes", systemImage: "note.text")
                        .font(.headline)
                        .foregroundStyle(.primary)
                    Spacer()
                    Image(systemName: "chevron.down")
                        .font(.caption.weight(.semibold))
                        .foregroundStyle(.secondary)
                        .rotationEffect(.degrees(isNotesExpanded ? 180 : 0))
                }
            }

            if isNotesExpanded {
                TextEditor(text: $noteText)
                    .frame(minHeight: 120)
                    .scrollContentBackground(.hidden)
                    .padding(12)
                    .background(Color(.secondarySystemBackground))
                    .clipShape(.rect(cornerRadius: 12))
                    .overlay(alignment: .topLeading) {
                        if noteText.isEmpty {
                            Text("Take notes here...")
                                .foregroundStyle(.tertiary)
                                .padding(.horizontal, 16)
                                .padding(.vertical, 20)
                                .allowsHitTesting(false)
                        }
                    }
            }
        }
        .padding(.top, 8)
    }
}

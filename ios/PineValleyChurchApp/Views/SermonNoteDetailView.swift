import SwiftUI

/// Detail view for a published `sermon_notes` row: navy/gold serif design,
/// Main Scripture section, and fill-in-the-blanks with per-blank Reveal.
/// Personal notes stay available through the pencil button, which opens the
/// existing editor bound to the local template note for this row.
struct SermonNoteDetailView: View {
    let row: SermonNoteRow

    private let store = SermonNotesStore.shared
    @State private var revealedBlankIds: Set<Int> = []

    private var allRevealed: Bool {
        let blanks = row.renderedBlanks
        return !blanks.isEmpty && blanks.allSatisfy { revealedBlankIds.contains($0.index) }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                hero
                mainScriptureSection
                blanksSection
            }
            .padding(.vertical, 20)
            .padding(.bottom, 28)
        }
        .background(Color(.systemGroupedBackground))
        .scrollDismissesKeyboard(.immediately)
        .navigationTitle("Sermon Notes")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                NavigationLink(value: SermonNoteRef(id: row.id)) {
                    Image(systemName: "square.and.pencil")
                }
                .accessibilityLabel("Take personal notes")
            }
        }
    }

    // MARK: - Hero

    private var hero: some View {
        VStack(alignment: .leading, spacing: 14) {
            if let series = row.series?.trimmingCharacters(in: .whitespacesAndNewlines), !series.isEmpty {
                Text(series)
                    .font(.caption.weight(.semibold))
                    .tracking(0.5)
                    .foregroundStyle(Theme.gold)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 5)
                    .background(Theme.gold.opacity(0.14))
                    .clipShape(.capsule)
            }

            Text(row.title.isEmpty ? "Untitled Sermon" : row.title)
                .font(.title2.bold())
                .fontDesign(.serif)
                .foregroundStyle(.white)
                .fixedSize(horizontal: false, vertical: true)

            VStack(alignment: .leading, spacing: 4) {
                if !row.speaker.isEmpty {
                    Label(row.speaker, systemImage: "person.fill")
                        .font(.subheadline)
                        .foregroundStyle(.white.opacity(0.85))
                }
                Label(row.formattedDate, systemImage: "calendar")
                    .font(.subheadline)
                    .foregroundStyle(.white.opacity(0.7))
            }

            if let videoId = row.youtubeVideoId?.trimmingCharacters(in: .whitespacesAndNewlines), !videoId.isEmpty {
                youTubeEmbed(videoId)
            }
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            LinearGradient(colors: [Theme.navy, Theme.navyDeep], startPoint: .topLeading, endPoint: .bottomTrailing)
        )
        .clipShape(.rect(cornerRadius: 20))
        .shadow(color: Theme.navy.opacity(0.3), radius: 12, y: 6)
        .padding(.horizontal, 20)
    }

    /// Inline 16:9 player plus a fallback link that opens YouTube.
    private func youTubeEmbed(_ videoId: String) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            YouTubeWebView(videoID: videoId)
                .aspectRatio(16.0 / 9.0, contentMode: .fit)
                .clipShape(.rect(cornerRadius: 12))

            if let url = URL(string: "https://www.youtube.com/watch?v=\(videoId)") {
                Link(destination: url) {
                    HStack(spacing: 6) {
                        Image(systemName: "play.rectangle.fill")
                        Text("Watch on YouTube")
                    }
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(Theme.gold)
                }
            }
        }
    }

    // MARK: - Main Scripture

    private var mainScriptureSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("MAIN SCRIPTURE")
                .font(.caption.weight(.bold))
                .tracking(1)
                .foregroundStyle(Theme.gold)
                .padding(.horizontal, 20)

            VStack(alignment: .leading, spacing: 18) {
                ForEach(row.mainScriptures) { scripture in
                    scriptureBlock(scripture)
                }
            }
            .padding(18)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Color(.secondarySystemBackground))
            .clipShape(.rect(cornerRadius: 16))
            .padding(.horizontal, 20)
        }
    }

    /// Reference in bold serif, passage below; reference-only when the row
    /// carries no passage text. References always wrap — never truncated.
    private func scriptureBlock(_ scripture: ParsedScripture) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(displayReference(scripture))
                .font(.subheadline.weight(.bold))
                .fontDesign(.serif)
                .foregroundStyle(Theme.navyText)
                .fixedSize(horizontal: false, vertical: true)

            if let text = scripture.passageText?.trimmingCharacters(in: .whitespacesAndNewlines), !text.isEmpty {
                Text(text)
                    .font(.subheadline)
                    .foregroundStyle(.primary)
                    .lineSpacing(6)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private func displayReference(_ scripture: ParsedScripture) -> String {
        guard let translation = scripture.translation?.trimmingCharacters(in: .whitespaces), !translation.isEmpty else {
            return scripture.reference
        }
        return "\(scripture.reference) (\(translation))"
    }

    // MARK: - Fill in the Blanks

    private var blanksSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(alignment: .firstTextBaseline) {
                Text("FILL IN THE BLANKS")
                    .font(.caption.weight(.bold))
                    .tracking(1)
                    .foregroundStyle(Theme.gold)
                Spacer()
                Button {
                    if allRevealed {
                        revealedBlankIds.removeAll()
                    } else {
                        revealedBlankIds = Set(row.renderedBlanks.map(\.index))
                    }
                } label: {
                    Text(allRevealed ? "Hide all" : "Reveal all")
                        .font(.caption.weight(.semibold))
                        .foregroundStyle(Theme.navyText)
                }
            }
            .padding(.horizontal, 20)

            VStack(spacing: 12) {
                ForEach(row.renderedBlanks) { blank in
                    blankCard(blank)
                }
            }
            .padding(.horizontal, 20)
        }
    }

    /// The user's typed answer for a blank, stored on the local template note
    /// so it persists across launches and stays in sync with the editor.
    private func userAnswerBinding(_ blankIndex: Int) -> Binding<String> {
        Binding(
            get: {
                guard let note = store.notes.first(where: { $0.id == row.id }),
                      note.blanks.indices.contains(blankIndex) else { return "" }
                return note.blanks[blankIndex].answer
            },
            set: { newValue in
                guard var note = store.notes.first(where: { $0.id == row.id }),
                      note.blanks.indices.contains(blankIndex) else { return }
                note.blanks[blankIndex].answer = newValue
                store.upsert(note)
            }
        )
    }

    private func blankCard(_ blank: RenderedBlank) -> some View {
        let isRevealed = revealedBlankIds.contains(blank.index)

        return VStack(alignment: .leading, spacing: 12) {
            HStack(alignment: .top) {
                Text("\(blank.index + 1)")
                    .font(.caption.weight(.bold))
                    .monospacedDigit()
                    .foregroundStyle(.white)
                    .frame(width: 22, height: 22)
                    .background(Theme.navy)
                    .clipShape(.circle)
                Spacer()
                Button {
                    if isRevealed {
                        revealedBlankIds.remove(blank.index)
                    } else {
                        revealedBlankIds.insert(blank.index)
                    }
                } label: {
                    Label(isRevealed ? "Hide" : "Reveal", systemImage: isRevealed ? "eye.slash" : "eye")
                        .font(.caption.weight(.semibold))
                        .foregroundStyle(Theme.navyText)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(Theme.gold.opacity(isRevealed ? 0.18 : 0.3))
                        .clipShape(.capsule)
                }
                .buttonStyle(.plain)
            }

            FillablePromptView(
                prompt: blank.prompt,
                answer: userAnswerBinding(blank.index),
                isRevealed: isRevealed,
                publishedAnswers: blank.filledAnswers
            )

            if isRevealed {
                let answers = blank.filledAnswers
                if answers.isEmpty {
                    Text("Answer not provided yet.")
                        .font(.footnote.italic())
                        .foregroundStyle(.secondary)
                } else {
                    ForEach(Array(answers.enumerated()), id: \.offset) { _, answer in
                        HStack(alignment: .firstTextBaseline, spacing: 6) {
                            Image(systemName: "checkmark")
                                .font(.caption2.weight(.bold))
                                .foregroundStyle(Theme.gold)
                            Text(answer)
                                .font(.subheadline.weight(.semibold))
                                .foregroundStyle(Theme.navyText)
                                .fixedSize(horizontal: false, vertical: true)
                        }
                    }
                }
            }

            if !blank.scriptures.isEmpty {
                VStack(alignment: .leading, spacing: 10) {
                    ForEach(blank.scriptures) { scripture in
                        blankScriptureBlock(scripture)
                    }
                }
                .padding(.top, 2)
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 16))
    }

    private func blankScriptureBlock(_ scripture: BlankScripture) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(scripture.reference)
                .font(.caption.weight(.bold))
                .fontDesign(.serif)
                .foregroundStyle(Theme.navyText)
                .fixedSize(horizontal: false, vertical: true)

            if let text = scripture.passageText?.trimmingCharacters(in: .whitespacesAndNewlines), !text.isEmpty {
                Text(text)
                    .font(.footnote)
                    .foregroundStyle(.secondary)
                    .lineSpacing(5)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 10)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Theme.gold.opacity(0.1))
        .clipShape(.rect(cornerRadius: 10))
    }
}

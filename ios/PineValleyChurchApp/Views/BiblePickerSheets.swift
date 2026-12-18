import SwiftUI

// MARK: - Book & Chapter Picker

struct BibleBookPickerSheet: View {
    let books: [BibleBook]
    let currentChapterId: String?
    let onSelect: (String) -> Void

    var body: some View {
        NavigationStack {
            List(books) { book in
                NavigationLink {
                    BibleChapterGrid(book: book, currentChapterId: currentChapterId, onSelect: onSelect)
                } label: {
                    HStack {
                        Text(book.name)
                            .font(.body)
                        Spacer()
                        if currentChapterId?.hasPrefix("\(book.id).") == true {
                            Circle()
                                .fill(Theme.pineLight)
                                .frame(width: 8, height: 8)
                        }
                    }
                }
            }
            .listStyle(.insetGrouped)
            .navigationTitle("Books")
            .navigationBarTitleDisplayMode(.inline)
        }
        .presentationDetents([.medium, .large])
        .presentationContentInteraction(.scrolls)
    }
}

struct BibleChapterGrid: View {
    let book: BibleBook
    let currentChapterId: String?
    let onSelect: (String) -> Void

    private let columns = Array(repeating: GridItem(.adaptive(minimum: 48), spacing: 10), count: 1)

    var body: some View {
        ScrollView {
            LazyVGrid(columns: [GridItem(.adaptive(minimum: 48), spacing: 10)], spacing: 10) {
                ForEach(book.readableChapters) { chapterRef in
                    Button {
                        onSelect(chapterRef.id)
                    } label: {
                        Text(chapterRef.number)
                            .font(.body.weight(.semibold))
                            .foregroundStyle(chapterRef.id == currentChapterId ? .white : .primary)
                            .frame(width: 48, height: 48)
                            .background(
                                chapterRef.id == currentChapterId
                                    ? Theme.pineLight
                                    : Color(.secondarySystemBackground),
                                in: .rect(cornerRadius: 12)
                            )
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
        }
        .navigationTitle(book.name)
        .navigationBarTitleDisplayMode(.inline)
    }
}

// MARK: - Translation Picker

struct BibleTranslationSheet: View {
    let bibles: [BibleSummary]
    let selectedId: String?
    let onSelect: (BibleSummary) -> Void

    @State private var filterText: String = ""

    private var filtered: [BibleSummary] {
        guard !filterText.trimmingCharacters(in: .whitespaces).isEmpty else { return bibles }
        return bibles.filter {
            $0.name.localizedStandardContains(filterText)
                || $0.displayAbbreviation.localizedStandardContains(filterText)
                || $0.language.name.localizedStandardContains(filterText)
        }
    }

    var body: some View {
        NavigationStack {
            List(filtered) { bible in
                Button {
                    onSelect(bible)
                } label: {
                    HStack(spacing: 12) {
                        Text(bible.displayAbbreviation)
                            .font(.caption.weight(.bold))
                            .foregroundStyle(Theme.pineLight)
                            .lineLimit(1)
                            .minimumScaleFactor(0.6)
                            .frame(width: 54, height: 32)
                            .background(Theme.pineLight.opacity(0.12))
                            .clipShape(.rect(cornerRadius: 8))

                        VStack(alignment: .leading, spacing: 2) {
                            Text(bible.name)
                                .font(.subheadline.weight(.medium))
                                .foregroundStyle(.primary)
                                .lineLimit(2)
                            Text(bible.language.name)
                                .font(.caption)
                                .foregroundStyle(.secondary)
                        }

                        Spacer()

                        if bible.id == selectedId {
                            Image(systemName: "checkmark")
                                .font(.body.weight(.semibold))
                                .foregroundStyle(Theme.pineLight)
                        }
                    }
                }
                .buttonStyle(.plain)
            }
            .listStyle(.insetGrouped)
            .searchable(text: $filterText, placement: .navigationBarDrawer(displayMode: .always), prompt: "Filter translations")
            .navigationTitle("Translation")
            .navigationBarTitleDisplayMode(.inline)
            .overlay {
                if filtered.isEmpty {
                    ContentUnavailableView.search(text: filterText)
                }
            }
        }
        .presentationDetents([.medium, .large])
        .presentationContentInteraction(.scrolls)
    }
}

// MARK: - Search

struct BibleSearchSheet: View {
    let bible: BibleSummary?
    let onSelect: (_ chapterId: String, _ verseNumber: Int?) -> Void

    @State private var query: String = ""
    @State private var results: BibleSearchData?
    @State private var isSearching: Bool = false
    @State private var errorMessage: String?
    @FocusState private var isFieldFocused: Bool

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                searchField

                if isSearching {
                    Spacer()
                    ProgressView()
                    Spacer()
                } else if let errorMessage {
                    errorState(errorMessage)
                } else if let results {
                    resultsList(results)
                } else {
                    emptyPrompt
                }
            }
            .background(Color(.systemBackground))
            .navigationTitle("Search Scripture")
            .navigationBarTitleDisplayMode(.inline)
        }
        .presentationDetents([.large])
        .onAppear { isFieldFocused = true }
    }

    private var searchField: some View {
        HStack(spacing: 8) {
            Image(systemName: "magnifyingglass")
                .foregroundStyle(.secondary)

            TextField("Keyword or reference (e.g. John 3:16)", text: $query)
                .focused($isFieldFocused)
                .submitLabel(.search)
                .autocorrectionDisabled()
                .onSubmit { runSearch() }

            if !query.isEmpty {
                Button {
                    query = ""
                    results = nil
                    errorMessage = nil
                } label: {
                    Image(systemName: "xmark.circle.fill")
                        .foregroundStyle(.tertiary)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 10)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 12))
        .padding(.horizontal, 20)
        .padding(.vertical, 12)
    }

    private func resultsList(_ data: BibleSearchData) -> some View {
        let verses = data.verses ?? []
        let passages = data.passages ?? []

        return Group {
            if verses.isEmpty && passages.isEmpty {
                ContentUnavailableView(
                    "No Results",
                    systemImage: "text.book.closed",
                    description: Text("Nothing found for \"\(data.query ?? query)\" in \(bible?.displayAbbreviation ?? "this translation").")
                )
            } else {
                List {
                    if !passages.isEmpty {
                        Section("Passages") {
                            ForEach(passages) { passage in
                                Button {
                                    selectPassage(passage)
                                } label: {
                                    resultRow(reference: passage.reference, text: cleanedPassageText(passage.content))
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    if !verses.isEmpty {
                        Section(versesHeader(total: data.total, shown: verses.count)) {
                            ForEach(verses) { verse in
                                Button {
                                    selectVerse(verse)
                                } label: {
                                    resultRow(reference: verse.reference, text: verse.text ?? "")
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                }
                .listStyle(.insetGrouped)
            }
        }
    }

    private func resultRow(reference: String, text: String) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(reference)
                .font(.subheadline.weight(.bold))
                .foregroundStyle(Theme.pineLight)
            if !text.isEmpty {
                Text(text)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .lineLimit(3)
            }
        }
        .padding(.vertical, 2)
    }

    private var emptyPrompt: some View {
        VStack(spacing: 10) {
            Image(systemName: "text.magnifyingglass")
                .font(.system(size: 34))
                .foregroundStyle(.tertiary)
            Text("Search by keyword or verse reference")
                .font(.subheadline)
                .foregroundStyle(.secondary)
            if let bible {
                Text("Searching in \(bible.displayAbbreviation)")
                    .font(.caption)
                    .foregroundStyle(.tertiary)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    private func errorState(_ message: String) -> some View {
        VStack(spacing: 12) {
            Text(message)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 32)
            Button("Try Again") { runSearch() }
                .font(.subheadline.weight(.semibold))
                .foregroundStyle(Theme.pineLight)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    // MARK: - Actions

    private func runSearch() {
        let trimmed = query.trimmingCharacters(in: .whitespacesAndNewlines)
        guard let bible, !trimmed.isEmpty else { return }
        isSearching = true
        errorMessage = nil
        Task {
            do {
                let data = try await BibleService.search(bibleId: bible.id, query: trimmed)
                results = data
            } catch {
                errorMessage = (error as? BibleServiceError)?.errorDescription
                    ?? "Search failed. Check your connection and try again."
            }
            isSearching = false
        }
    }

    private func selectVerse(_ verse: BibleSearchVerse) {
        let chapterId = verse.chapterId ?? chapterId(fromVerseId: verse.id)
        onSelect(chapterId, verseNumber(fromVerseId: verse.id))
    }

    private func selectPassage(_ passage: BibleSearchPassage) {
        if let chapterId = passage.chapterIds?.first {
            onSelect(chapterId, verseNumber(fromVerseId: passage.id))
        } else {
            onSelect(chapterId(fromVerseId: passage.id), verseNumber(fromVerseId: passage.id))
        }
    }

    /// Converts a verse id like "JHN.3.16" to its chapter id "JHN.3".
    private func chapterId(fromVerseId id: String) -> String {
        let parts = id.split(separator: ".")
        guard parts.count >= 2 else { return id }
        return parts.prefix(2).joined(separator: ".")
    }

    private func verseNumber(fromVerseId id: String) -> Int? {
        let parts = id.split(separator: ".")
        guard parts.count >= 3 else { return nil }
        return Int(parts[2].split(separator: "-").first ?? "")
    }

    private func cleanedPassageText(_ content: String?) -> String {
        guard let content else { return "" }
        return content
            .replacingOccurrences(of: "\\[\\d+\\]", with: "", options: .regularExpression)
            .replacingOccurrences(of: "<[^>]+>", with: " ", options: .regularExpression)
            .replacingOccurrences(of: "\\s+", with: " ", options: .regularExpression)
            .trimmingCharacters(in: .whitespacesAndNewlines)
    }

    private func versesHeader(total: Int?, shown: Int) -> String {
        if let total, total > shown {
            return "Verses (\(shown) of \(total))"
        }
        return "Verses"
    }
}

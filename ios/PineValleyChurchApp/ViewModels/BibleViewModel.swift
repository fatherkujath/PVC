import SwiftUI
import Observation

@Observable
final class BibleViewModel {
    var bibles: [BibleSummary] = []
    var books: [BibleBook] = []
    var chapter: BibleChapterContent?
    var verses: [BibleVerseLine] = []
    var selectedBible: BibleSummary?

    var isLoading: Bool = false
    var errorMessage: String?

    /// Verse number the reading view should scroll to once content is rendered.
    var pendingScrollVerse: Int?

    private var hasLoaded: Bool = false
    private var lastRequestedChapterId: String?
    private let defaults = UserDefaults.standard

    private static let bibleKey = "bible.lastBibleId"
    private static let chapterKey = "bible.lastChapterId"
    private static let verseKey = "bible.lastVerseNumber"

    var currentBookName: String {
        guard let chapter else { return "" }
        return books.first { $0.id == chapter.bookId }?.name ?? chapter.reference
    }

    var currentBook: BibleBook? {
        guard let chapter else { return nil }
        return books.first { $0.id == chapter.bookId }
    }

    private var allChapterIds: [String] {
        books.flatMap { $0.readableChapters.map(\.id) }
    }

    var canGoPrevious: Bool {
        guard let chapter, let index = allChapterIds.firstIndex(of: chapter.id) else { return false }
        return index > 0
    }

    var canGoNext: Bool {
        guard let chapter, let index = allChapterIds.firstIndex(of: chapter.id) else { return false }
        return index < allChapterIds.count - 1
    }

    func loadInitial() async {
        guard !hasLoaded else { return }
        hasLoaded = true
        await bootstrap()
    }

    func retry() async {
        if selectedBible == nil || books.isEmpty {
            await bootstrap()
        } else if let target = lastRequestedChapterId {
            await openChapter(id: target)
        } else {
            await bootstrap()
        }
    }

    /// Loads the bible catalog, restores the saved translation and reading
    /// position, and fetches the chapter the user last had open.
    private func bootstrap() async {
        isLoading = true
        errorMessage = nil
        do {
            let savedBibleId = defaults.string(forKey: Self.bibleKey)
            let list = try await BibleService.fetchBibles()
            guard !list.isEmpty else { throw BibleServiceError.empty }
            bibles = Self.sorted(Self.deduplicated(list, preferredId: savedBibleId))

            let bible = bibles.first { $0.id == savedBibleId } ?? Self.defaultBible(from: bibles)
            selectedBible = bible

            books = try await BibleService.fetchBooks(bibleId: bible.id)

            let savedChapterId = defaults.string(forKey: Self.chapterKey)
            guard let target = validChapterId(savedChapterId) ?? defaultChapterId() else {
                throw BibleServiceError.empty
            }
            if defaults.object(forKey: Self.verseKey) != nil {
                pendingScrollVerse = defaults.integer(forKey: Self.verseKey)
            }
            try await loadChapter(id: target)
        } catch {
            errorMessage = Self.friendlyMessage(for: error)
        }
        isLoading = false
    }

    func selectBible(_ bible: BibleSummary) async {
        guard bible.id != selectedBible?.id else { return }
        let previousChapterId = chapter?.id
        selectedBible = bible
        defaults.set(bible.id, forKey: Self.bibleKey)

        isLoading = true
        errorMessage = nil
        do {
            books = try await BibleService.fetchBooks(bibleId: bible.id)
            guard let target = validChapterId(previousChapterId) ?? defaultChapterId() else {
                throw BibleServiceError.empty
            }
            try await loadChapter(id: target)
        } catch {
            errorMessage = Self.friendlyMessage(for: error)
        }
        isLoading = false
    }

    func openChapter(id: String, scrollToVerse: Int? = nil) async {
        isLoading = true
        errorMessage = nil
        pendingScrollVerse = scrollToVerse
        do {
            try await loadChapter(id: id)
        } catch {
            errorMessage = Self.friendlyMessage(for: error)
        }
        isLoading = false
    }

    func goNext() async {
        await moveChapter(by: 1)
    }

    func goPrevious() async {
        await moveChapter(by: -1)
    }

    /// Persists the verse the reader is currently scrolled to.
    func saveScrollVerse(_ verseNumber: Int?) {
        guard let verseNumber else { return }
        defaults.set(verseNumber, forKey: Self.verseKey)
    }

    // MARK: - Private

    private func moveChapter(by offset: Int) async {
        guard let chapter, let index = allChapterIds.firstIndex(of: chapter.id) else { return }
        let newIndex = index + offset
        guard allChapterIds.indices.contains(newIndex) else { return }
        await openChapter(id: allChapterIds[newIndex])
    }

    private func loadChapter(id: String) async throws {
        guard let bible = selectedBible else { return }
        lastRequestedChapterId = id
        let content = try await BibleService.fetchChapter(bibleId: bible.id, chapterId: id)
        chapter = content
        verses = BibleVerseParser.parse(content.content)
        defaults.set(id, forKey: Self.chapterKey)
    }

    private func validChapterId(_ id: String?) -> String? {
        guard let id, allChapterIds.contains(id) else { return nil }
        return id
    }

    private func defaultChapterId() -> String? {
        let ids = allChapterIds
        if ids.contains("JHN.1") { return "JHN.1" }
        return ids.first
    }

    /// Collapses multiple editions of the same translation (e.g. text vs audio
    /// versions sharing an abbreviation) into a single entry per language.
    /// Prefers the user's previously selected edition, otherwise the lowest id
    /// (API.Bible's "-01" ids are the standard text editions).
    private nonisolated static func deduplicated(_ list: [BibleSummary], preferredId: String?) -> [BibleSummary] {
        var byKey: [String: BibleSummary] = [:]
        var order: [String] = []
        for bible in list {
            let abbreviation = bible.abbreviation.trimmingCharacters(in: .whitespaces).lowercased()
            let identity = abbreviation.isEmpty ? bible.name.trimmingCharacters(in: .whitespaces).lowercased() : abbreviation
            let key = "\(bible.language.id.lowercased())|\(identity)"
            guard let existing = byKey[key] else {
                byKey[key] = bible
                order.append(key)
                continue
            }
            if existing.id == preferredId { continue }
            if bible.id == preferredId || bible.id < existing.id {
                byKey[key] = bible
            }
        }
        return order.compactMap { byKey[$0] }
    }

    private nonisolated static func sorted(_ list: [BibleSummary]) -> [BibleSummary] {
        list.sorted { a, b in
            let aEnglish = a.language.id.lowercased() == "eng"
            let bEnglish = b.language.id.lowercased() == "eng"
            if aEnglish != bEnglish { return aEnglish }
            if a.language.name != b.language.name { return a.language.name < b.language.name }
            return a.name < b.name
        }
    }

    private nonisolated static func defaultBible(from list: [BibleSummary]) -> BibleSummary {
        let english = list.filter { $0.language.id.lowercased() == "eng" }
        if let kjv = english.first(where: { $0.abbreviation.uppercased().contains("KJV") || $0.name.localizedCaseInsensitiveContains("King James") }) {
            return kjv
        }
        return english.first ?? list[0]
    }

    private nonisolated static func friendlyMessage(for error: Error) -> String {
        if let serviceError = error as? BibleServiceError {
            return serviceError.errorDescription ?? "Something went wrong."
        }
        if let urlError = error as? URLError {
            switch urlError.code {
            case .notConnectedToInternet, .networkConnectionLost, .dataNotAllowed:
                return "No internet connection. Check your network and try again."
            case .timedOut:
                return "The request timed out. Please try again."
            default:
                return "Couldn't reach the Bible service. Please try again."
            }
        }
        return "Something went wrong loading Scripture. Please try again."
    }
}

import Foundation

/// Generic wrapper for API.Bible responses: `{ "data": ... }`
nonisolated struct BibleDataResponse<T: Codable>: Codable {
    let data: T
}

nonisolated struct BibleSummary: Codable, Identifiable, Hashable {
    let id: String
    let name: String
    let abbreviation: String
    let abbreviationLocal: String?
    let description: String?
    let language: BibleLanguage

    var displayAbbreviation: String {
        abbreviationLocal ?? abbreviation
    }
}

nonisolated struct BibleLanguage: Codable, Hashable {
    let id: String
    let name: String
}

nonisolated struct BibleBook: Codable, Identifiable, Hashable {
    let id: String
    let name: String
    let abbreviation: String?
    let chapters: [BibleChapterRef]?

    /// Chapters excluding non-numeric entries like "intro".
    var readableChapters: [BibleChapterRef] {
        (chapters ?? []).filter { Int($0.number) != nil }
    }
}

nonisolated struct BibleChapterRef: Codable, Identifiable, Hashable {
    let id: String
    let bookId: String
    let number: String
}

nonisolated struct BibleChapterContent: Codable, Hashable {
    let id: String
    let bibleId: String
    let bookId: String
    let number: String
    let reference: String
    let content: String
    let copyright: String?
}

nonisolated struct BibleSearchData: Codable {
    let query: String?
    let total: Int?
    let verses: [BibleSearchVerse]?
    let passages: [BibleSearchPassage]?
}

nonisolated struct BibleSearchVerse: Codable, Identifiable, Hashable {
    let id: String
    let bookId: String?
    let chapterId: String?
    let reference: String
    let text: String?
}

nonisolated struct BibleSearchPassage: Codable, Identifiable, Hashable {
    let id: String
    let bookId: String?
    let chapterIds: [String]?
    let reference: String
    let content: String?
}

/// A single parsed verse (or preface block) for the reading view.
nonisolated struct BibleVerseLine: Identifiable, Hashable {
    let id: Int
    let number: String?
    let text: String
}

/// Parses API.Bible plain-text chapter content with `[n]` verse markers
/// into individual verse lines for rendering.
nonisolated enum BibleVerseParser {
    static func parse(_ content: String) -> [BibleVerseLine] {
        let marker = /\[(\d+)\]/
        let matches = content.matches(of: marker)

        guard !matches.isEmpty else {
            let trimmed = content.trimmingCharacters(in: .whitespacesAndNewlines)
            return trimmed.isEmpty ? [] : [BibleVerseLine(id: 0, number: nil, text: trimmed)]
        }

        var lines: [BibleVerseLine] = []

        if let first = matches.first {
            let preface = String(content[content.startIndex..<first.range.lowerBound])
                .trimmingCharacters(in: .whitespacesAndNewlines)
            if !preface.isEmpty {
                lines.append(BibleVerseLine(id: 0, number: nil, text: preface))
            }
        }

        for (index, match) in matches.enumerated() {
            let start = match.range.upperBound
            let end = index + 1 < matches.count ? matches[index + 1].range.lowerBound : content.endIndex
            let text = String(content[start..<end])
                .replacingOccurrences(of: "\n", with: " ")
                .trimmingCharacters(in: .whitespacesAndNewlines)
            let number = Int(match.output.1) ?? (index + 1)
            if !text.isEmpty {
                lines.append(BibleVerseLine(id: number, number: String(number), text: text))
            }
        }

        return lines
    }
}

import Foundation

/// A published row from the church-managed `sermon_notes` Supabase table.
///
/// The jsonb columns vary in shape between rows, so every nested type decodes
/// tolerantly: scriptures may arrive as objects (`{ reference, passage_text }`
/// or `{ reference, text }`) or as plain reference strings, and blanks may use
/// `text`/`prompt` and `answer`/`answers` naming. `parsed_v2.scriptures`
/// entries carry `afterBlankIndex` (which blank a verse belongs to) and
/// `isMainScripture`; entries with a null `afterBlankIndex` are main scriptures.
nonisolated struct SermonNoteRow: Decodable, Identifiable, Hashable, Sendable {
    let id: String
    let title: String
    let speaker: String
    let date: Date
    let series: String?
    /// Joined reference string, e.g. "Psalm 77:13-14 (NIV) · Mark 5:21-29 (NIV)".
    let mainScripture: String?
    let fillInBlanks: [RemoteFillBlank]?
    let parsedV2: ParsedV2?
    let youtubeVideoId: String?
    let isPublished: Bool?

    var formattedDate: String {
        date.formatted(.dateTime.month(.wide).day().year())
    }

    /// "August 2026" grouping key for the browse list.
    var monthKey: String {
        date.formatted(.dateTime.month(.wide).year())
    }
}

/// A fill-in-the-blank item from the `fill_in_blanks` jsonb column
/// (or `parsed_v2.fill_in_blanks`). Decodes `prompt`/`text`,
/// `answers: [..]`/`answer`, and string-or-object scriptures.
nonisolated struct RemoteFillBlank: Decodable, Hashable, Sendable {
    let prompt: String
    let answers: [String]
    let scriptures: [BlankScripture]

    private enum CodingKeys: String, CodingKey {
        case prompt, text, answers, answer, scriptures
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        prompt = (try? c.decode(String.self, forKey: .prompt))
            ?? (try? c.decode(String.self, forKey: .text))
            ?? ""

        if let list = try? c.decode([String].self, forKey: .answers) {
            answers = list
        } else if let single = try? c.decode(String.self, forKey: .answers) {
            answers = [single]
        } else if let single = try? c.decode(String.self, forKey: .answer) {
            answers = [single]
        } else {
            answers = []
        }

        scriptures = (try? c.decode([BlankScripture].self, forKey: .scriptures)) ?? []
    }
}

/// A scripture attached to a blank. Accepts either a plain reference string
/// ("Matthew 18:20") or an object with `reference` + `passage_text`/`text`.
nonisolated struct BlankScripture: Decodable, Hashable, Sendable, Identifiable {
    let reference: String
    let passageText: String?

    var id: String { "\(reference)#\(passageText ?? "")" }

    private enum CodingKeys: String, CodingKey {
        case reference, passageText, text
    }

    init(reference: String, passageText: String? = nil) {
        self.reference = reference
        self.passageText = passageText
    }

    init(from decoder: Decoder) throws {
        if let plain = try? decoder.singleValueContainer().decode(String.self) {
            reference = plain
            passageText = nil
            return
        }
        let c = try decoder.container(keyedBy: CodingKeys.self)
        reference = (try? c.decode(String.self, forKey: .reference)) ?? ""
        passageText = (try? c.decode(String.self, forKey: .passageText))
            ?? (try? c.decode(String.self, forKey: .text))
    }
}

/// One `parsed_v2.scriptures` entry. `afterBlankIndex == nil` (or
/// `isMainScripture == true`) means it belongs to the Main Scripture section.
nonisolated struct ParsedScripture: Decodable, Hashable, Sendable, Identifiable {
    let reference: String
    let passageText: String?
    let translation: String?
    let isMainScripture: Bool?
    let afterBlankIndex: Int?

    var id: String { "\(reference)#\(afterBlankIndex.map(String.init) ?? "main")" }

    private enum CodingKeys: String, CodingKey {
        case reference, passageText, text, translation
        case isMainScripture, afterBlankIndex
    }

    init(reference: String, passageText: String? = nil, translation: String? = nil, isMainScripture: Bool? = nil, afterBlankIndex: Int? = nil) {
        self.reference = reference
        self.passageText = passageText
        self.translation = translation
        self.isMainScripture = isMainScripture
        self.afterBlankIndex = afterBlankIndex
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        reference = (try? c.decode(String.self, forKey: .reference)) ?? ""
        passageText = (try? c.decode(String.self, forKey: .passageText))
            ?? (try? c.decode(String.self, forKey: .text))
        translation = try? c.decode(String.self, forKey: .translation)
        isMainScripture = try? c.decode(Bool.self, forKey: .isMainScripture)
        afterBlankIndex = try? c.decode(Int.self, forKey: .afterBlankIndex)
    }
}

/// The `parsed_v2` jsonb object.
nonisolated struct ParsedV2: Decodable, Hashable, Sendable {
    let title: String?
    let speaker: String?
    let date: String?
    let scriptures: [ParsedScripture]?
    let fillInBlanks: [RemoteFillBlank]?
}

/// A blank plus every scripture that should render beneath it
/// (the blank's own refs merged with parsed_v2 entries keyed by index).
nonisolated struct RenderedBlank: Identifiable, Hashable, Sendable {
    let index: Int
    let prompt: String
    let answers: [String]
    let scriptures: [BlankScripture]

    var id: Int { index }

    /// Non-empty published answers, trimmed. A single string that packs
    /// several answers together ("word one, word two") is split on commas so
    /// each one reveals as its own line; already-listed answers pass through.
    var filledAnswers: [String] {
        answers
            .flatMap { $0.split(separator: ",") }
            .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
            .filter { !$0.isEmpty }
    }
}

extension SermonNoteRow {
    /// Main Scripture section content: parsed entries flagged as main (or
    /// not attached to a blank). Falls back to the joined `main_scripture`
    /// string when parsed_v2 is missing or empty.
    var mainScriptures: [ParsedScripture] {
        if let parsed = parsedV2?.scriptures, !parsed.isEmpty {
            let main = parsed.filter { $0.isMainScripture == true || $0.afterBlankIndex == nil }
            if !main.isEmpty { return main }
        }
        if let raw = mainScripture?.trimmingCharacters(in: .whitespacesAndNewlines), !raw.isEmpty {
            return [ParsedScripture(reference: raw, isMainScripture: true)]
        }
        return []
    }

    /// Compact joined references for cards, e.g. "Psalm 77:13-14 · Mark 5:21-29".
    var scriptureSummary: String {
        let refs = mainScriptures.map(\.reference).filter { !$0.isEmpty }
        return refs.joined(separator: " · ")
    }

    /// Blanks to render, each merged with its scriptures.
    var renderedBlanks: [RenderedBlank] {
        let blanks: [RemoteFillBlank]
        if let top = fillInBlanks, !top.isEmpty {
            blanks = top
        } else if let parsed = parsedV2?.fillInBlanks, !parsed.isEmpty {
            blanks = parsed
        } else {
            return []
        }

        let parsedScriptures = parsedV2?.scriptures ?? []
        return blanks.enumerated().map { idx, blank in
            var attached = blank.scriptures
            for parsed in parsedScriptures where parsed.afterBlankIndex == idx {
                if !attached.contains(where: { $0.reference == parsed.reference }) {
                    attached.append(BlankScripture(reference: parsed.reference, passageText: parsed.passageText))
                }
            }
            return RenderedBlank(index: idx, prompt: blank.prompt, answers: blank.answers, scriptures: attached)
        }
    }

    var hasBlanks: Bool { !renderedBlanks.isEmpty }
}

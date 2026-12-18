import Foundation

/// A scripture passage attached to a sermon note (mirrors the
/// `scriptures` jsonb column on the `sermon_notes` table:
/// { reference, translation, text }).
nonisolated struct ScripturePassage: Codable, Hashable, Sendable, Identifiable {
    var id: String
    var reference: String
    var translation: String
    var text: String

    init(id: String = UUID().uuidString, reference: String = "", translation: String = "", text: String = "") {
        self.id = id
        self.reference = reference
        self.translation = translation
        self.text = text
    }

    private enum CodingKeys: String, CodingKey {
        case id, reference, translation, text
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = try c.decodeIfPresent(String.self, forKey: .id) ?? UUID().uuidString
        reference = try c.decodeIfPresent(String.self, forKey: .reference) ?? ""
        translation = try c.decodeIfPresent(String.self, forKey: .translation) ?? ""
        text = try c.decodeIfPresent(String.self, forKey: .text) ?? ""
    }

    /// "James 3:1-6 (NIV)" — reference with the translation appended.
    var displayReference: String {
        guard !reference.isEmpty else { return "" }
        return translation.isEmpty ? reference : "\(reference) (\(translation))"
    }
}

nonisolated struct FillInBlank: Codable, Hashable, Sendable, Identifiable {
    var id: String
    var prompt: String
    /// Scripture reference this blank belongs to (mirrors `verseRef` in the
    /// `fill_in_blanks` jsonb column).
    var verseRef: String
    /// The user's typed answer — local only, never synced.
    var answer: String

    init(id: String = UUID().uuidString, prompt: String = "", verseRef: String = "", answer: String = "") {
        self.id = id
        self.prompt = prompt
        self.verseRef = verseRef
        self.answer = answer
    }

    private enum CodingKeys: String, CodingKey {
        case id, prompt, verseRef, answer
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = try c.decodeIfPresent(String.self, forKey: .id) ?? UUID().uuidString
        prompt = try c.decodeIfPresent(String.self, forKey: .prompt) ?? ""
        verseRef = try c.decodeIfPresent(String.self, forKey: .verseRef) ?? ""
        answer = try c.decodeIfPresent(String.self, forKey: .answer) ?? ""
    }
}

nonisolated struct SermonNote: Codable, Identifiable, Hashable, Sendable {
    var id: String
    var title: String
    var speaker: String
    var date: Date
    var scriptures: [ScripturePassage]
    var blanks: [FillInBlank]
    var keyPoints: String
    var personalNotes: String
    var prayerResponse: String
    var lastEdited: Date
    var isCurrentWeek: Bool
    var isRemoteTemplate: Bool
    /// YouTube video this note is linked to (matches `youtube_video_id`
    /// on the `sermon_notes` table). Notes are scoped per sermon video.
    var youtubeVideoId: String?

    var sermonId: String { id }

    /// Joined display references for compact rows/cards,
    /// e.g. "James 3:1-6 (NIV) · Proverbs 18:21 (NKJV)".
    var scriptureSummary: String {
        scriptures.map(\.displayReference).filter { !$0.isEmpty }.joined(separator: " · ")
    }

    init(
        id: String = UUID().uuidString,
        title: String = "",
        speaker: String = "",
        date: Date = Date(),
        scriptures: [ScripturePassage] = [],
        blanks: [FillInBlank] = [],
        keyPoints: String = "",
        personalNotes: String = "",
        prayerResponse: String = "",
        lastEdited: Date = Date(),
        isCurrentWeek: Bool = false,
        isRemoteTemplate: Bool = false,
        youtubeVideoId: String? = nil
    ) {
        self.id = id
        self.title = title
        self.speaker = speaker
        self.date = date
        self.scriptures = scriptures
        self.blanks = blanks
        self.keyPoints = keyPoints
        self.personalNotes = personalNotes
        self.prayerResponse = prayerResponse
        self.lastEdited = lastEdited
        self.isCurrentWeek = isCurrentWeek
        self.isRemoteTemplate = isRemoteTemplate
        self.youtubeVideoId = youtubeVideoId
    }

    // Legacy decoding support — older stored notes had a single
    // mainScripture string (and before that fillInBlank1/2/3 + prompts).
    private enum CodingKeys: String, CodingKey {
        case id, title, speaker, date, scriptures, blanks
        case keyPoints, personalNotes, prayerResponse, lastEdited
        case isCurrentWeek, isRemoteTemplate, youtubeVideoId
        case mainScripture
        case fillInBlank1, fillInBlank2, fillInBlank3
        case fillInBlank1Prompt, fillInBlank2Prompt, fillInBlank3Prompt
    }

    func encode(to encoder: Encoder) throws {
        var c = encoder.container(keyedBy: CodingKeys.self)
        try c.encode(id, forKey: .id)
        try c.encode(title, forKey: .title)
        try c.encode(speaker, forKey: .speaker)
        try c.encode(date, forKey: .date)
        try c.encode(scriptures, forKey: .scriptures)
        try c.encode(blanks, forKey: .blanks)
        try c.encode(keyPoints, forKey: .keyPoints)
        try c.encode(personalNotes, forKey: .personalNotes)
        try c.encode(prayerResponse, forKey: .prayerResponse)
        try c.encode(lastEdited, forKey: .lastEdited)
        try c.encode(isCurrentWeek, forKey: .isCurrentWeek)
        try c.encode(isRemoteTemplate, forKey: .isRemoteTemplate)
        try c.encodeIfPresent(youtubeVideoId, forKey: .youtubeVideoId)
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = try c.decode(String.self, forKey: .id)
        title = try c.decodeIfPresent(String.self, forKey: .title) ?? ""
        speaker = try c.decodeIfPresent(String.self, forKey: .speaker) ?? ""
        date = try c.decodeIfPresent(Date.self, forKey: .date) ?? Date()
        keyPoints = try c.decodeIfPresent(String.self, forKey: .keyPoints) ?? ""
        personalNotes = try c.decodeIfPresent(String.self, forKey: .personalNotes) ?? ""
        prayerResponse = try c.decodeIfPresent(String.self, forKey: .prayerResponse) ?? ""
        lastEdited = try c.decodeIfPresent(Date.self, forKey: .lastEdited) ?? Date()
        isCurrentWeek = try c.decodeIfPresent(Bool.self, forKey: .isCurrentWeek) ?? false
        isRemoteTemplate = try c.decodeIfPresent(Bool.self, forKey: .isRemoteTemplate) ?? false
        youtubeVideoId = try c.decodeIfPresent(String.self, forKey: .youtubeVideoId)

        if let stored = try c.decodeIfPresent([ScripturePassage].self, forKey: .scriptures) {
            scriptures = stored
        } else if let legacy = try c.decodeIfPresent(String.self, forKey: .mainScripture),
                  !legacy.isEmpty {
            // Migrate the old single-string main_scripture field.
            scriptures = [ScripturePassage(reference: legacy)]
        } else {
            scriptures = []
        }

        if let blanks = try c.decodeIfPresent([FillInBlank].self, forKey: .blanks) {
            self.blanks = blanks
        } else {
            // Migrate from legacy 3-blank format
            let p1 = try c.decodeIfPresent(String.self, forKey: .fillInBlank1Prompt) ?? ""
            let p2 = try c.decodeIfPresent(String.self, forKey: .fillInBlank2Prompt) ?? ""
            let p3 = try c.decodeIfPresent(String.self, forKey: .fillInBlank3Prompt) ?? ""
            let a1 = try c.decodeIfPresent(String.self, forKey: .fillInBlank1) ?? ""
            let a2 = try c.decodeIfPresent(String.self, forKey: .fillInBlank2) ?? ""
            let a3 = try c.decodeIfPresent(String.self, forKey: .fillInBlank3) ?? ""
            var migrated: [FillInBlank] = []
            if !p1.isEmpty || !a1.isEmpty { migrated.append(FillInBlank(prompt: p1, answer: a1)) }
            if !p2.isEmpty || !a2.isEmpty { migrated.append(FillInBlank(prompt: p2, answer: a2)) }
            if !p3.isEmpty || !a3.isEmpty { migrated.append(FillInBlank(prompt: p3, answer: a3)) }
            self.blanks = migrated
        }
    }

    var shareText: String {
        let df = DateFormatter()
        df.dateStyle = .long
        var lines: [String] = []
        lines.append("✦ \(title.isEmpty ? "Sermon Notes" : title)")
        if !speaker.isEmpty { lines.append("Speaker: \(speaker)") }
        lines.append("Date: \(df.string(from: date))")
        if !scriptureSummary.isEmpty { lines.append("Scripture: \(scriptureSummary)") }
        lines.append("")
        let filled = blanks.filter { !$0.prompt.isEmpty || !$0.answer.isEmpty }
        if !filled.isEmpty {
            lines.append("— Key Ideas —")
            for b in filled {
                let p = b.prompt.isEmpty ? "•" : b.prompt
                let ref = b.verseRef.isEmpty ? "" : " (\(b.verseRef))"
                lines.append("\(p) \(b.answer)\(ref)")
            }
            lines.append("")
        }
        if !keyPoints.isEmpty {
            lines.append("— Key Points —")
            lines.append(keyPoints)
            lines.append("")
        }
        if !personalNotes.isEmpty {
            lines.append("— Personal Notes —")
            lines.append(personalNotes)
            lines.append("")
        }
        if !prayerResponse.isEmpty {
            lines.append("— Prayer Response —")
            lines.append(prayerResponse)
            lines.append("")
        }
        lines.append("Shared from Pine Valley Church app")
        return lines.joined(separator: "\n")
    }
}

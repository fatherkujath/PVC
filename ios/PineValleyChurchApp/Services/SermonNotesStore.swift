import Foundation
import SwiftUI

@Observable
@MainActor
final class SermonNotesStore {
    /// Single shared instance so every entry point (Media tab box, Bible
    /// tab notes panel) reads and writes the same in-memory notes. Separate
    /// instances each persisted their own full copy of the array, letting a
    /// stale instance silently overwrite another's saves.
    static let shared = SermonNotesStore()

    private let storageKey = "sermon_notes_v2"
    private(set) var notes: [SermonNote] = []
    private(set) var isLoadingRemote = false
    private(set) var remoteError: String?
    /// Published rows from the church `sermon_notes` table (new schema,
    /// decoded tolerantly), newest date first. Drives the archive browse
    /// list and the "This Week" matching logic.
    private(set) var publishedNotes: [SermonNoteRow] = []

    // MARK: - Video context (session state)

    /// The sermon video the user is currently viewing (set when a player
    /// opens). Session-only — resets on app relaunch.
    private(set) var activeSermon: YouTubeVideo?
    /// The video currently live-streaming, if any.
    private(set) var liveVideo: YouTubeVideo?
    /// Recent uploads, newest first (completed videos).
    private(set) var recentVideos: [YouTubeVideo] = []

    private init() {
        load()
        purgeSeeds()
        Task { await refreshFromRemote() }
    }

    /// Marks a video as the currently active sermon for notes scoping.
    func setActiveSermon(_ video: YouTubeVideo) {
        activeSermon = video
    }

    /// Updates the live/recent video context used for default note resolution.
    func updateVideoContext(live: YouTubeVideo?, recent: [YouTubeVideo]) {
        liveVideo = live
        recentVideos = recent
    }

    private func purgeSeeds() {
        let before = notes.count
        notes.removeAll { $0.id.hasPrefix("seed-") }
        if notes.count != before { persist() }
    }

    func load() {
        guard let data = UserDefaults.standard.data(forKey: storageKey) else { return }
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = .iso8601
        if let decoded = try? decoder.decode([SermonNote].self, from: data) {
            notes = decoded.sorted { $0.date > $1.date }
        }
    }

    private func persist() {
        let encoder = JSONEncoder()
        encoder.dateEncodingStrategy = .iso8601
        if let data = try? encoder.encode(notes) {
            UserDefaults.standard.set(data, forKey: storageKey)
        }
    }

    func upsert(_ note: SermonNote) {
        var updated = note
        updated.lastEdited = Date()
        if let idx = notes.firstIndex(where: { $0.id == note.id }) {
            notes[idx] = updated
        } else {
            notes.append(updated)
        }
        notes.sort { $0.date > $1.date }
        persist()
    }

    func delete(id: String) {
        notes.removeAll { $0.id == id }
        persist()
    }

    // MARK: - Per-sermon resolution

    /// The note linked to a specific YouTube video id.
    func note(linkedTo videoId: String) -> SermonNote? {
        notes.first { $0.youtubeVideoId == videoId }
    }

    /// The video that notes should target when creating a new note:
    /// the sermon the user opened, else the live stream, else the most
    /// recently completed upload.
    var contextVideo: YouTubeVideo? {
        activeSermon ?? liveVideo ?? recentVideos.first(where: { $0.id != liveVideo?.id })
    }

    /// True when the date falls inside the current week window (the last
    /// 7 days, with a day of slack for time zones and early uploads).
    private func isWithinCurrentWeek(_ date: Date) -> Bool {
        let now = Date()
        return date > now.addingTimeInterval(-7 * 24 * 3600)
            && date <= now.addingTimeInterval(24 * 3600)
    }

    /// The note both entry points (Media box, Bible panel) should show:
    /// 1. If the user opened a sermon this session → the note linked to it.
    /// 2. Else the newest published template inside the current week.
    /// 3. Else the note linked to the currently live video, if any.
    /// 4. Else the note linked to the most recently completed video.
    /// Templates often carry no YouTube link, so without step 2 an older
    /// video-linked note would hijack the "This Week's Notes" slot.
    var contextNote: SermonNote? {
        if let active = activeSermon, let linked = note(linkedTo: active.id) {
            return linked
        }
        if let newest = notes.first(where: { $0.isRemoteTemplate && isWithinCurrentWeek($0.date) }) {
            return newest
        }
        if let live = liveVideo, let linked = note(linkedTo: live.id) {
            return linked
        }
        for video in recentVideos where video.id != liveVideo?.id {
            if let linked = note(linkedTo: video.id) {
                return linked
            }
        }
        return nil
    }

    var pastNotes: [SermonNote] {
        guard let current = contextNote else { return notes }
        return notes.filter { $0.id != current.id }
    }

    /// Creates a local note bound to the current context video so personal
    /// notes stay scoped per sermon. Falls back to an unlinked note only
    /// when no videos are known yet (offline before first fetch).
    func createContextNote(personalNotes: String) -> SermonNote {
        let video = contextVideo
        let note = SermonNote(
            id: video.map { "video-\($0.id)" } ?? UUID().uuidString,
            title: video?.title ?? "",
            date: video?.publishedAt ?? Date(),
            personalNotes: personalNotes,
            youtubeVideoId: video?.id
        )
        upsert(note)
        return note
    }

    // MARK: - Remote templates

    /// Pull-to-refresh entry point.
    func refresh() async {
        await refreshFromRemote()
    }

    func refreshFromRemote() async {
        isLoadingRemote = true
        defer { isLoadingRemote = false }
        do {
            // The church Supabase project rejects `select=*` for anon reads —
            // every column must be named explicitly.
            let rows: [SermonNoteRow] = try await SupabaseService.shared.fetch(
                "sermon_notes",
                query: [
                    "select": "id,title,speaker,date,series,main_scripture,fill_in_blanks,parsed_v2,youtube_video_id,is_published",
                    "is_published": "eq.true",
                    "order": "date.desc"
                ],
                baseURL: SupabaseConfig.sermonNotesBaseURL,
                anonKey: SupabaseConfig.sermonNotesAnonKey
            )
            remoteError = nil
            publishedNotes = rows.sorted { $0.date > $1.date }
            merge(published: rows)
        } catch {
            remoteError = "\(error)"
        }
    }

    /// The published note the "This Week" card should show, matching the
    /// live page logic:
    /// 1. Exact `youtube_video_id` match on the sermon video the user opened.
    /// 2. Exact match on the currently live stream's video id.
    /// 3. Most recently published note dated within the last 7 days.
    /// Returns nil when nothing matches (caller shows "No sermon notes available.").
    var contextPublishedNote: SermonNoteRow? {
        if let active = activeSermon,
           let match = publishedNotes.first(where: { $0.youtubeVideoId == active.id }) {
            return match
        }
        if let live = liveVideo,
           let match = publishedNotes.first(where: { $0.youtubeVideoId == live.id }) {
            return match
        }
        return publishedNotes.first { isWithinCurrentWeek($0.date) }
    }

    /// Maps published rows into local `SermonNote` templates so the personal
    /// notes editor and the Bible tab panel keep working: blanks stay typeable,
    /// typed answers and personal fields survive re-syncs.
    private func merge(published rows: [SermonNoteRow]) {
        guard !rows.isEmpty else { return }

        for row in rows {
            let videoId = row.youtubeVideoId?.trimmingCharacters(in: .whitespaces)
            let linkedVideoId = (videoId?.isEmpty == false) ? videoId : nil

            // Match by row id first, then adopt any local note the user
            // created for the same video before the row was published.
            let existing = notes.first(where: { $0.id == row.id })
                ?? linkedVideoId.flatMap { vid in
                    notes.first(where: { !$0.isRemoteTemplate && $0.youtubeVideoId == vid })
                }

            let templateScriptures: [ScripturePassage] = row.mainScriptures.enumerated().map { idx, s in
                ScripturePassage(
                    id: "\(row.id)-scripture-\(idx)",
                    reference: s.reference,
                    translation: s.translation ?? "",
                    text: s.passageText ?? ""
                )
            }

            let templateBlanks: [FillInBlank] = row.renderedBlanks.enumerated().map { idx, blank in
                let existingAnswer = existing?.blanks.indices.contains(idx) == true
                    ? existing!.blanks[idx].answer
                    : ""
                return FillInBlank(
                    id: "\(row.id)-blank-\(idx)",
                    prompt: blank.prompt,
                    verseRef: blank.scriptures.first?.reference ?? "",
                    answer: existingAnswer
                )
            }

            let merged = SermonNote(
                id: row.id,
                title: row.title,
                speaker: row.speaker,
                date: row.date,
                scriptures: templateScriptures,
                blanks: templateBlanks,
                keyPoints: existing?.keyPoints ?? "",
                personalNotes: existing?.personalNotes ?? "",
                prayerResponse: existing?.prayerResponse ?? "",
                lastEdited: existing?.lastEdited ?? Date(),
                isCurrentWeek: false,
                isRemoteTemplate: true,
                youtubeVideoId: linkedVideoId
            )

            // Remove an adopted local duplicate so the template note is the
            // single note for this video.
            if let orphan = existing, orphan.id != row.id {
                notes.removeAll { $0.id == orphan.id }
            }

            if let idx = notes.firstIndex(where: { $0.id == row.id }) {
                notes[idx] = merged
            } else {
                notes.append(merged)
            }
        }

        notes.sort { $0.date > $1.date }
        persist()
    }

    func startNewWeekIfNeeded() {}
}

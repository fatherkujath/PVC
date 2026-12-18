import Foundation
import SwiftUI

@Observable
class ChurchDataViewModel {
    var sermons: [Sermon] = []
    var sermonSeries: [SermonSeries] = []
    var events: [ChurchEvent] = []
    /// Leadership rows from the church `leadership_members` table.
    var leadershipMembers: [StaffMember] = []
    var isLoadingLeadership: Bool = false
    /// Missionaries from the church `missionaries` table.
    var missionaries: [Missionary] = []
    var isLoadingMissions: Bool = false
    var youtubeVideos: [YouTubeVideo] = []
    var liveStream: YouTubeVideo?
    var isLive: Bool = false

    var isLoadingSermons: Bool = false
    var isLoadingEvents: Bool = false
    var isLoadingYouTube: Bool = false

    var sermonsError: String?
    var eventsError: String?
    var youtubeError: String?

    /// Raw published rows from the "sermons" table, used to overlay curated
    /// titles/series/thumbnails onto the YouTube feed (hybrid catalog).
    private(set) var sermonRows: [SupabaseSermon] = []

    private let service = SupabaseService.shared
    private let youtubeService = YouTubeService.shared
    private let cache = CacheManager.shared

    var hasLoadedOnce: Bool = false

    /// Last successful `refreshAll` start time, used to throttle automatic
    /// foreground refreshes so launch and scene activation don't double-fetch.
    private var lastRefreshAt = Date.distantPast

    var latestVideo: YouTubeVideo? {
        youtubeVideos.first
    }

    /// Month/year groups (e.g. "July 2026") for the sermon catalog,
    /// most recent month first.
    var youtubeSermonSeries: [YouTubeSermonSeries] {
        groupIntoMonths(youtubeVideos)
    }

    /// Feed videos with curated metadata applied for any video that has a
    /// matching published row in the "sermons" table (matched by YouTube ID
    /// extracted from the row's video URL). Unmatched videos pass through
    /// unchanged.
    var archiveVideos: [YouTubeVideo] {
        let lookup = sermonsByVideoID
        guard !lookup.isEmpty else { return youtubeVideos }
        return youtubeVideos.map { enrich($0, with: lookup[$0.id]) }
    }

    var nextSundayDate: Date {
        let cal = Calendar.current
        let now = Date()
        var comps = cal.dateComponents([.yearForWeekOfYear, .weekOfYear], from: now)
        comps.weekday = 1
        comps.hour = 10
        comps.minute = 30
        comps.second = 0
        if let next = cal.date(from: comps), next > now {
            return next
        }
        return cal.date(byAdding: .weekOfYear, value: 1, to: cal.date(from: comps) ?? now) ?? now
    }

    func loadAllData() async {
        if hasLoadedOnce { return }
        hasLoadedOnce = true
        loadCachedData()
        await refreshAll()
    }

    func retryYouTube() async {
        youtubeError = nil
        await fetchYouTubeVideos()
    }

    /// Minimum seconds between automatic (non-forced) refreshes.
    private static let autoRefreshInterval: TimeInterval = 15

    /// Refreshes all live data. `force` bypasses the throttle for
    /// pull-to-refresh; automatic foreground refreshes pass false.
    func refreshAll(force: Bool = true) async {
        let now = Date()
        if !force, now.timeIntervalSince(lastRefreshAt) < Self.autoRefreshInterval { return }
        lastRefreshAt = now
        async let s: () = fetchSermons()
        async let e: () = fetchEvents()
        async let a: () = fetchLeadership()
        async let m: () = fetchMissions()
        async let y: () = fetchYouTubeVideos()
        _ = await (s, e, a, m, y)
    }

    func fetchYouTubeVideos() async {
        isLoadingYouTube = true
        youtubeError = nil
        do {
            let videos = try await youtubeService.fetchRecentVideos()
            if !videos.isEmpty {
                youtubeVideos = videos
            }
        } catch {
            youtubeError = error.localizedDescription
        }
        do {
            let live = try await youtubeService.fetchLiveStream()
            liveStream = live
            isLive = live != nil
        } catch {
            // Live stream check is optional
        }
        // Feed the notes store so sermon notes resolve against the live
        // stream / most recent completed video when no sermon is open.
        SermonNotesStore.shared.updateVideoContext(live: liveStream, recent: youtubeVideos)
        isLoadingYouTube = false
    }

    func fetchSermons() async {
        isLoadingSermons = true
        sermonsError = nil
        do {
            let raw: [SupabaseSermon] = try await service.fetch(
                "sermons",
                query: [
                    "is_published": "eq.true",
                    "order": "sermon_date.desc"
                ],
                baseURL: SupabaseConfig.sermonNotesBaseURL,
                anonKey: SupabaseConfig.sermonNotesAnonKey
            )
            sermonRows = raw
            let mapped = raw.map { mapSermon($0) }
            sermons = mapped
            sermonSeries = groupIntoSeries(mapped)
            cache.saveSermons(raw)
        } catch {
            sermonsError = "Unable to load sermons"
        }
        isLoadingSermons = false
    }

    func fetchEvents() async {
        isLoadingEvents = true
        eventsError = nil
        do {
            let manualEvents: [SupabaseEvent] = try await service.fetch(
                "events",
                query: [
                    "is_published": "eq.true",
                    "order": "event_date.asc,sort_order.asc"
                ],
                baseURL: SupabaseConfig.sermonNotesBaseURL,
                anonKey: SupabaseConfig.sermonNotesAnonKey
            )

            let mapped = manualEvents.compactMap { mapManualEvent($0) }

            if !mapped.isEmpty {
                events = mapped.sorted { $0.date < $1.date }
                cache.saveEvents([], manual: manualEvents)
            }
        } catch {
            eventsError = "Unable to load events"
        }
        isLoadingEvents = false
    }

    /// Fetches active rows from the church-managed `leadership_members`
    /// table. Falls back to the bundled profiles when the table is empty or
    /// unreachable, so the Leadership screen always has content.
    func fetchLeadership() async {
        isLoadingLeadership = true
        defer { isLoadingLeadership = false }
        do {
            let raw: [SupabaseLeadershipMember] = try await service.fetch(
                "leadership_members",
                query: [
                    "select": "id,name,role,bio,image_url,section,is_active,sort_order",
                    "is_active": "eq.true",
                    "order": "sort_order.asc"
                ],
                baseURL: SupabaseConfig.sermonNotesBaseURL,
                anonKey: SupabaseConfig.sermonNotesAnonKey
            )
            let mapped = raw.map { row in
                StaffMember(
                    id: row.id,
                    name: row.name,
                    role: row.role ?? "",
                    imageURL: row.imageUrl ?? "",
                    bio: row.bio ?? "",
                    email: nil,
                    section: (row.section?.isEmpty == false) ? row.section! : "Staff"
                )
            }
            if !mapped.isEmpty {
                leadershipMembers = mapped
            }
        } catch {
            // Bundled profiles remain in place; leadership content is not critical.
        }
    }

    /// Fetches active rows from the church-managed `missionaries` table.
    /// On failure the Missions screen shows its empty state.
    func fetchMissions() async {
        isLoadingMissions = true
        defer { isLoadingMissions = false }
        do {
            let raw: [SupabaseMissionary] = try await service.fetch(
                "missionaries",
                query: [
                    // Column-level anon grants on the church project deny select=*;
                    // only these columns are readable.
                    "select": "id,name,description,is_active,sort_order",
                    "is_active": "eq.true",
                    "order": "sort_order.asc"
                ],
                baseURL: SupabaseConfig.sermonNotesBaseURL,
                anonKey: SupabaseConfig.sermonNotesAnonKey
            )
            missionaries = raw.map { row in
                Missionary(id: row.id, name: row.name, blurb: row.description ?? "")
            }
        } catch {
            // Missions list stays empty; the screen shows its empty state.
        }
    }

    private func mapSermon(_ s: SupabaseSermon) -> Sermon {
        Sermon(
            id: s.id,
            title: s.title,
            speaker: s.speaker,
            date: s.sermonDate,
            duration: "",
            seriesName: s.series ?? "Messages",
            description: s.description ?? "",
            imageURL: s.thumbnailUrl ?? "https://images.unsplash.com/photo-1438232992991-995b7058bbb3?w=800&h=500&fit=crop",
            videoURL: s.videoUrl
        )
    }

    private func mapPCOEvent(_ e: SupabasePCOEvent) -> ChurchEvent? {
        guard let start = e.startsAt else { return nil }
        return ChurchEvent(
            id: e.id,
            title: e.name,
            description: e.description ?? "",
            date: start,
            endDate: e.endsAt,
            location: e.location ?? "Pine Valley Church",
            imageURL: e.imageUrl ?? "https://images.unsplash.com/photo-1438232992991-995b7058bbb3?w=800&h=500&fit=crop",
            category: .community,
            registrationURL: nil,
            buttonText: nil
        )
    }

    private func mapManualEvent(_ e: SupabaseEvent) -> ChurchEvent? {
        guard let d = e.eventDate else { return nil }
        let eventDate: Date
        if let startTime = e.startTime {
            let formatter = DateFormatter()
            formatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
            formatter.locale = Locale(identifier: "en_US_POSIX")
            let dateOnly = DateFormatter()
            dateOnly.dateFormat = "yyyy-MM-dd"
            dateOnly.locale = Locale(identifier: "en_US_POSIX")
            let dateStr = dateOnly.string(from: d)
            eventDate = formatter.date(from: "\(dateStr) \(startTime)") ?? d
        } else {
            eventDate = d
        }

        return ChurchEvent(
            id: e.id,
            title: e.title,
            description: e.description ?? "",
            date: eventDate,
            endDate: nil,
            location: e.location ?? "Pine Valley Church",
            imageURL: e.imageUrl ?? "https://images.unsplash.com/photo-1438232992991-995b7058bbb3?w=800&h=500&fit=crop",
            category: EventCategory.from(raw: e.category),
            registrationURL: e.externalLink,
            buttonText: e.buttonText?.isEmpty == false ? e.buttonText : nil
        )
    }

    private func groupIntoSeries(_ sermons: [Sermon]) -> [SermonSeries] {
        let grouped = Dictionary(grouping: sermons) { $0.seriesName }
        return grouped.map { key, value in
            let sorted = value.sorted { $0.date > $1.date }
            return SermonSeries(
                id: key,
                name: key,
                description: "\(sorted.count) messages",
                imageURL: sorted.first?.imageURL ?? "",
                sermons: sorted
            )
        }.sorted { ($0.sermons.first?.date ?? .distantPast) > ($1.sermons.first?.date ?? .distantPast) }
    }

    /// Published sermon rows keyed by the YouTube ID extracted from their
    /// stored video URL. Rows without a parseable video URL are excluded.
    private var sermonsByVideoID: [String: SupabaseSermon] {
        var dict: [String: SupabaseSermon] = [:]
        for row in sermonRows {
            if let id = Self.youtubeVideoID(from: row.videoUrl), dict[id] == nil {
                dict[id] = row
            }
        }
        return dict
    }

    /// Overlays a matched sermon row's curated title/description/thumbnail
    /// onto the feed video. The video ID and dates stay untouched so player
    /// navigation and notes scoping keep working.
    private func enrich(_ video: YouTubeVideo, with row: SupabaseSermon?) -> YouTubeVideo {
        guard let row else { return video }
        let description = row.description?.isEmpty == false ? row.description! : video.description
        let thumbnail = row.thumbnailUrl?.isEmpty == false ? row.thumbnailUrl! : video.thumbnailURL
        return YouTubeVideo(
            id: video.id,
            title: row.title,
            description: description,
            thumbnailURL: thumbnail,
            publishedAt: video.publishedAt,
            channelTitle: video.channelTitle,
            isLive: video.isLive
        )
    }

    /// Extracts the video ID from any common YouTube URL format
    /// (watch?v=, youtu.be/, embed/, live/, shorts/) or a bare video ID.
    nonisolated static func youtubeVideoID(from urlString: String?) -> String? {
        guard let raw = urlString?.trimmingCharacters(in: .whitespacesAndNewlines), !raw.isEmpty else { return nil }

        let idCharacters = CharacterSet(charactersIn: "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_")
        if !raw.contains("/"), !raw.contains("?"), raw.unicodeScalars.allSatisfy({ idCharacters.contains($0) }) {
            return raw
        }

        guard let components = URLComponents(string: raw) else { return nil }
        if let v = components.queryItems?.first(where: { $0.name == "v" })?.value, !v.isEmpty {
            return v
        }

        let segments = components.path.split(separator: "/").map(String.init)
        let host = components.host?.lowercased() ?? ""
        if host.contains("youtu.be") {
            return segments.first
        }
        let pathKeys: Set<String> = ["embed", "live", "shorts", "v"]
        if let idx = segments.firstIndex(where: { pathKeys.contains($0.lowercased()) }), idx + 1 < segments.count {
            return segments[idx + 1]
        }
        return nil
    }

    /// Groups the feed (with curated "sermons" metadata applied where a row
    /// matches) by calendar month of each video's corrected stream date.
    /// Group ids use "yyyy-MM" so sorting the ids descending yields the most
    /// recent month first; videos are newest-first within each month.
    private func groupIntoMonths(_ videos: [YouTubeVideo]) -> [YouTubeSermonSeries] {
        let lookup = sermonsByVideoID
        let calendar = Calendar.current
        var groups: [String: [YouTubeVideo]] = [:]

        for video in videos {
            let enriched = enrich(video, with: lookup[video.id])
            let comps = calendar.dateComponents([.year, .month], from: enriched.publishedAt)
            let key = String(format: "%04d-%02d", comps.year ?? 0, comps.month ?? 0)
            groups[key, default: []].append(enriched)
        }

        let formatter = DateFormatter()
        formatter.dateFormat = "MMMM yyyy"

        return groups.map { key, vids in
            let sorted = vids.sorted { $0.publishedAt > $1.publishedAt }
            let name = sorted.first.map { formatter.string(from: $0.publishedAt) } ?? key
            return YouTubeSermonSeries(
                id: key,
                name: name,
                videos: sorted,
                thumbnailURL: sorted.first?.thumbnailURL ?? ""
            )
        }.sorted { $0.id > $1.id }
    }

    private func loadCachedData() {
        if let cached = cache.loadSermons() {
            sermonRows = cached
            let mapped = cached.map { mapSermon($0) }
            if !mapped.isEmpty {
                sermons = mapped
                sermonSeries = groupIntoSeries(mapped)
            }
        }

        if let (pco, manual) = cache.loadEvents() {
            var allEvents: [ChurchEvent] = []
            allEvents.append(contentsOf: pco.compactMap { mapPCOEvent($0) })
            allEvents.append(contentsOf: manual.compactMap { mapManualEvent($0) })
            if !allEvents.isEmpty {
                events = allEvents.sorted { $0.date < $1.date }
            }
        }
    }
}

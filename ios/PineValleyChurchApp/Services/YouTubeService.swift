import Foundation

nonisolated enum YouTubeError: Error, LocalizedError, Sendable {
    case missingCredentials
    case httpError(Int, String)
    case noData
    case quotaExceeded

    var errorDescription: String? {
        switch self {
        case .missingCredentials:
            return "YouTube API key or Channel ID is not configured."
        case .httpError(let code, let body):
            return "YouTube API error (\(code)): \(body)"
        case .noData:
            return "No data returned from YouTube API."
        case .quotaExceeded:
            return "YouTube daily quota exceeded. Showing cached videos."
        }
    }
}

class YouTubeService {
    static let shared = YouTubeService()

    private let baseURL = "https://www.googleapis.com/youtube/v3"
    private let cacheKey = "youtube_videos_cache_v1"
    private let cacheDateKey = "youtube_videos_cache_date_v1"
    private let uploadsPlaylistKey = "youtube_uploads_playlist_id_v1"
    private let liveCacheKey = "youtube_live_cache_v1"
    private let cacheTTL: TimeInterval = 60 * 60 * 6
    private let liveCacheTTL: TimeInterval = 5 * 60

    private var apiKey: String {
        Config.EXPO_PUBLIC_YOUTUBE_API_KEY
    }
    private var channelID: String {
        Config.EXPO_PUBLIC_YOUTUBE_CHANNEL_ID
    }

    private let decoder: JSONDecoder = {
        let d = JSONDecoder()
        return d
    }()

    private let isoFormatter: ISO8601DateFormatter = {
        let f = ISO8601DateFormatter()
        f.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        return f
    }()

    private let isoBasic: ISO8601DateFormatter = {
        let f = ISO8601DateFormatter()
        f.formatOptions = [.withInternetDateTime]
        return f
    }()

    func fetchRecentVideos(maxResults: Int = 50, forceRefresh: Bool = false) async throws -> [YouTubeVideo] {
        guard !apiKey.isEmpty, !channelID.isEmpty else {
            throw YouTubeError.missingCredentials
        }

        if !forceRefresh, let cached = loadCachedVideos(), isCacheFresh() {
            return cached
        }

        do {
            let playlistId = try await fetchUploadsPlaylistId()
            var videos = try await fetchVideosFromPlaylist(playlistId: playlistId, maxResults: maxResults)
            videos = await applyStreamDates(to: videos)
            saveCachedVideos(videos)
            return videos
        } catch {
            if let cached = loadCachedVideos(), !cached.isEmpty {
                return cached
            }
            throw error
        }
    }

    private func fetchUploadsPlaylistId() async throws -> String {
        if let cached = UserDefaults.standard.string(forKey: uploadsPlaylistKey), !cached.isEmpty {
            return cached
        }

        var components = URLComponents(string: "\(baseURL)/channels")
        components?.queryItems = [
            URLQueryItem(name: "part", value: "contentDetails"),
            URLQueryItem(name: "id", value: channelID),
            URLQueryItem(name: "key", value: apiKey)
        ]

        guard let url = components?.url else { throw YouTubeError.noData }

        let (data, response) = try await URLSession.shared.data(from: url)

        if let http = response as? HTTPURLResponse, !(200...299).contains(http.statusCode) {
            let body = String(data: data, encoding: .utf8) ?? "Unknown error"
            if http.statusCode == 403 && body.contains("quotaExceeded") {
                throw YouTubeError.quotaExceeded
            }
            throw YouTubeError.httpError(http.statusCode, body)
        }

        let result = try decoder.decode(YouTubeChannelsResponse.self, from: data)
        guard let uploads = result.items?.first?.contentDetails?.relatedPlaylists?.uploads, !uploads.isEmpty else {
            throw YouTubeError.noData
        }
        UserDefaults.standard.set(uploads, forKey: uploadsPlaylistKey)
        return uploads
    }

    private func fetchVideosFromPlaylist(playlistId: String, maxResults: Int) async throws -> [YouTubeVideo] {
        var components = URLComponents(string: "\(baseURL)/playlistItems")
        components?.queryItems = [
            URLQueryItem(name: "part", value: "snippet"),
            URLQueryItem(name: "playlistId", value: playlistId),
            URLQueryItem(name: "maxResults", value: "\(min(maxResults, 50))"),
            URLQueryItem(name: "key", value: apiKey)
        ]

        guard let url = components?.url else { throw YouTubeError.noData }

        let (data, response) = try await URLSession.shared.data(from: url)

        if let http = response as? HTTPURLResponse, !(200...299).contains(http.statusCode) {
            let body = String(data: data, encoding: .utf8) ?? "Unknown error"
            if http.statusCode == 403 && body.contains("quotaExceeded") {
                throw YouTubeError.quotaExceeded
            }
            throw YouTubeError.httpError(http.statusCode, body)
        }

        let result = try decoder.decode(YouTubePlaylistItemsResponse.self, from: data)
        return (result.items ?? []).compactMap { mapPlaylistItem($0) }
    }

    /// Checks the channel for an active live broadcast via the YouTube Data
    /// API (`search.list` with `eventType=live`, 100 quota units/call). The
    /// result — including "not live" — is cached for 5 minutes so foreground
    /// refreshes don't burn through the daily quota. Returns nil when the
    /// channel is not currently live.
    func fetchLiveStream() async throws -> YouTubeVideo? {
        guard !apiKey.isEmpty, !channelID.isEmpty else {
            throw YouTubeError.missingCredentials
        }

        if let cached = loadCachedLiveStream() {
            return cached
        }

        var components = URLComponents(string: "\(baseURL)/search")
        components?.queryItems = [
            URLQueryItem(name: "part", value: "snippet"),
            URLQueryItem(name: "channelId", value: channelID),
            URLQueryItem(name: "eventType", value: "live"),
            URLQueryItem(name: "type", value: "video"),
            URLQueryItem(name: "maxResults", value: "1"),
            URLQueryItem(name: "key", value: apiKey)
        ]
        guard let url = components?.url else { throw YouTubeError.noData }

        let (data, response) = try await URLSession.shared.data(from: url)
        if let http = response as? HTTPURLResponse, !(200...299).contains(http.statusCode) {
            let body = String(data: data, encoding: .utf8) ?? "Unknown error"
            if http.statusCode == 403 && body.contains("quotaExceeded") {
                throw YouTubeError.quotaExceeded
            }
            throw YouTubeError.httpError(http.statusCode, body)
        }

        let result = try decoder.decode(YouTubeSearchResponse.self, from: data)
        let video = result.items?.first.flatMap { mapSearchItem($0) }
        saveCachedLiveStream(video)
        return video
    }

    private func mapSearchItem(_ item: YouTubeSearchItem) -> YouTubeVideo? {
        guard let videoId = item.id.videoId, !videoId.isEmpty else { return nil }
        let snippet = item.snippet
        var published = Date()
        if let raw = snippet.publishedAt {
            published = isoFormatter.date(from: raw) ?? isoBasic.date(from: raw) ?? Date()
        }
        let thumbnail = snippet.thumbnails?.high?.url
            ?? snippet.thumbnails?.medium?.url
            ?? snippet.thumbnails?.default?.url
            ?? ""
        return YouTubeVideo(
            id: videoId,
            title: snippet.title ?? "",
            description: snippet.description ?? "",
            thumbnailURL: thumbnail,
            publishedAt: published,
            channelTitle: snippet.channelTitle ?? "",
            isLive: true
        )
    }

    /// Corrects each video's date to the stream's `actualStartTime` (from
    /// `videos?part=liveStreamingDetails`) when available — the upload's
    /// `publishedAt` can lag behind the actual stream date. Failures are
    /// non-fatal: the original dates are kept.
    private func applyStreamDates(to videos: [YouTubeVideo]) async -> [YouTubeVideo] {
        guard !videos.isEmpty else { return videos }

        var components = URLComponents(string: "\(baseURL)/videos")
        components?.queryItems = [
            URLQueryItem(name: "part", value: "liveStreamingDetails"),
            URLQueryItem(name: "id", value: videos.map(\.id).joined(separator: ",")),
            URLQueryItem(name: "key", value: apiKey)
        ]
        guard let url = components?.url else { return videos }

        do {
            let (data, response) = try await URLSession.shared.data(from: url)
            if let http = response as? HTTPURLResponse, !(200...299).contains(http.statusCode) {
                return videos
            }
            let result = try decoder.decode(YouTubeVideosResponse.self, from: data)

            var startDates: [String: Date] = [:]
            for item in result.items ?? [] {
                guard let id = item.id, let raw = item.liveStreamingDetails?.actualStartTime else { continue }
                if let date = isoFormatter.date(from: raw) ?? isoBasic.date(from: raw) {
                    startDates[id] = date
                }
            }
            guard !startDates.isEmpty else { return videos }

            return videos.map { video in
                guard let corrected = startDates[video.id] else { return video }
                return YouTubeVideo(
                    id: video.id,
                    title: video.title,
                    description: video.description,
                    thumbnailURL: video.thumbnailURL,
                    publishedAt: corrected,
                    channelTitle: video.channelTitle,
                    isLive: video.isLive
                )
            }
            .sorted { $0.publishedAt > $1.publishedAt }
        } catch {
            return videos
        }
    }

    func testConnection() async -> String {
        guard !apiKey.isEmpty else { return "API Key is empty" }
        guard !channelID.isEmpty else { return "Channel ID is empty" }

        do {
            let videos = try await fetchRecentVideos(maxResults: 1, forceRefresh: true)
            if videos.isEmpty {
                return "Connected but no videos found for channel: \(channelID)"
            }
            return "OK - found \(videos.count) video(s)"
        } catch {
            return error.localizedDescription
        }
    }

    private func mapPlaylistItem(_ item: YouTubePlaylistItem) -> YouTubeVideo? {
        guard let snippet = item.snippet, let videoId = snippet.resourceId?.videoId else { return nil }

        var publishedDate = Date()
        if let dateStr = snippet.publishedAt {
            if let d = isoFormatter.date(from: dateStr) {
                publishedDate = d
            } else if let d = isoBasic.date(from: dateStr) {
                publishedDate = d
            }
        }

        let thumbnailURL = snippet.thumbnails?.high?.url
            ?? snippet.thumbnails?.medium?.url
            ?? snippet.thumbnails?.default?.url
            ?? ""

        return YouTubeVideo(
            id: videoId,
            title: snippet.title ?? "",
            description: snippet.description ?? "",
            thumbnailURL: thumbnailURL,
            publishedAt: publishedDate,
            channelTitle: snippet.channelTitle ?? "",
            isLive: false
        )
    }

    // MARK: - Caching

    private func isCacheFresh() -> Bool {
        guard let date = UserDefaults.standard.object(forKey: cacheDateKey) as? Date else { return false }
        return Date().timeIntervalSince(date) < cacheTTL
    }

    private func loadCachedLiveStream() -> YouTubeVideo? {
        guard let data = UserDefaults.standard.data(forKey: liveCacheKey),
              let entry = try? JSONDecoder().decode(LiveCacheEntry.self, from: data),
              Date().timeIntervalSince(entry.checkedAt) < liveCacheTTL else {
            return nil
        }
        return entry.video?.toVideo()
    }

    private func saveCachedLiveStream(_ video: YouTubeVideo?) {
        let entry = LiveCacheEntry(checkedAt: Date(), video: video.map(CachedVideo.init(from:)))
        if let data = try? JSONEncoder().encode(entry) {
            UserDefaults.standard.set(data, forKey: liveCacheKey)
        }
    }

    private func loadCachedVideos() -> [YouTubeVideo]? {
        guard let data = UserDefaults.standard.data(forKey: cacheKey) else { return nil }
        guard let cached = try? JSONDecoder().decode([CachedVideo].self, from: data) else { return nil }
        return cached.map { $0.toVideo() }
    }

    private func saveCachedVideos(_ videos: [YouTubeVideo]) {
        let cached = videos.map { CachedVideo(from: $0) }
        if let data = try? JSONEncoder().encode(cached) {
            UserDefaults.standard.set(data, forKey: cacheKey)
            UserDefaults.standard.set(Date(), forKey: cacheDateKey)
        }
    }
}

nonisolated private struct LiveCacheEntry: Codable, Sendable {
    let checkedAt: Date
    let video: CachedVideo?
}

nonisolated private struct CachedVideo: Codable, Sendable {
    let id: String
    let title: String
    let description: String
    let thumbnailURL: String
    let publishedAt: Date
    let channelTitle: String
    let isLive: Bool

    init(from v: YouTubeVideo) {
        self.id = v.id
        self.title = v.title
        self.description = v.description
        self.thumbnailURL = v.thumbnailURL
        self.publishedAt = v.publishedAt
        self.channelTitle = v.channelTitle
        self.isLive = v.isLive
    }

    func toVideo() -> YouTubeVideo {
        YouTubeVideo(
            id: id,
            title: title,
            description: description,
            thumbnailURL: thumbnailURL,
            publishedAt: publishedAt,
            channelTitle: channelTitle,
            isLive: isLive
        )
    }
}

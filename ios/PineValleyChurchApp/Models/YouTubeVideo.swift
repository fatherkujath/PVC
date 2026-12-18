import Foundation

nonisolated struct YouTubeVideo: Identifiable, Hashable, Sendable {
    let id: String
    let title: String
    let description: String
    let thumbnailURL: String
    let publishedAt: Date
    let channelTitle: String
    let isLive: Bool

    var youtubeURL: URL? {
        URL(string: "https://www.youtube.com/watch?v=\(id)")
    }

    var embedURL: URL? {
        URL(string: "https://www.youtube.com/embed/\(id)")
    }
}

nonisolated struct YouTubeSearchResponse: Codable, Sendable {
    let items: [YouTubeSearchItem]?
    let pageInfo: YouTubePageInfo?
}

nonisolated struct YouTubeSearchItem: Codable, Sendable {
    let id: YouTubeVideoID
    let snippet: YouTubeSnippet
}

nonisolated struct YouTubeVideoID: Codable, Sendable {
    let kind: String?
    let videoId: String?
}

nonisolated struct YouTubeSnippet: Codable, Sendable {
    let publishedAt: String?
    let title: String?
    let description: String?
    let channelTitle: String?
    let thumbnails: YouTubeThumbnails?
    let liveBroadcastContent: String?
}

nonisolated struct YouTubeThumbnails: Codable, Sendable {
    let high: YouTubeThumbnail?
    let medium: YouTubeThumbnail?
    let `default`: YouTubeThumbnail?
}

nonisolated struct YouTubeThumbnail: Codable, Sendable {
    let url: String?
    let width: Int?
    let height: Int?
}

nonisolated struct YouTubePageInfo: Codable, Sendable {
    let totalResults: Int?
    let resultsPerPage: Int?
}

nonisolated struct YouTubeChannelsResponse: Codable, Sendable {
    let items: [YouTubeChannelItem]?
}

nonisolated struct YouTubeChannelItem: Codable, Sendable {
    let contentDetails: YouTubeChannelContentDetails?
}

nonisolated struct YouTubeChannelContentDetails: Codable, Sendable {
    let relatedPlaylists: YouTubeRelatedPlaylists?
}

nonisolated struct YouTubeRelatedPlaylists: Codable, Sendable {
    let uploads: String?
}

nonisolated struct YouTubePlaylistItemsResponse: Codable, Sendable {
    let items: [YouTubePlaylistItem]?
}

nonisolated struct YouTubePlaylistItem: Codable, Sendable {
    let snippet: YouTubePlaylistItemSnippet?
}

nonisolated struct YouTubePlaylistItemSnippet: Codable, Sendable {
    let publishedAt: String?
    let title: String?
    let description: String?
    let channelTitle: String?
    let thumbnails: YouTubeThumbnails?
    let resourceId: YouTubeResourceId?
}

nonisolated struct YouTubeResourceId: Codable, Sendable {
    let videoId: String?
}

nonisolated struct YouTubeVideosResponse: Codable, Sendable {
    let items: [YouTubeVideoDetailsItem]?
}

nonisolated struct YouTubeVideoDetailsItem: Codable, Sendable {
    let id: String?
    let liveStreamingDetails: YouTubeLiveStreamingDetails?
}

nonisolated struct YouTubeLiveStreamingDetails: Codable, Sendable {
    let actualStartTime: String?
    let actualEndTime: String?
    let scheduledStartTime: String?
}

nonisolated struct YouTubeSermonSeries: Identifiable, Hashable, Sendable {
    let id: String
    let name: String
    let videos: [YouTubeVideo]
    let thumbnailURL: String
}

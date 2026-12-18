import Foundation

nonisolated enum BibleServiceError: LocalizedError {
    case missingKey
    case badURL
    case http(Int)
    case empty

    var errorDescription: String? {
        switch self {
        case .missingKey:
            return "The Bible API key isn't configured yet."
        case .badURL:
            return "Invalid Bible API request."
        case .http(let code):
            if code == 401 || code == 403 {
                return "The Bible service rejected the API key."
            }
            return "The Bible service returned an error (\(code))."
        case .empty:
            return "No Bible translations are available on this plan."
        }
    }
}

/// Client for the API.Bible REST API (scripture.api.bible) with on-disk caching.
/// Chapters and catalogs are served from cache for 24 hours; stale copies are
/// kept as an offline fallback for up to 30 days per API.Bible's terms.
nonisolated enum BibleService {
    private static let baseURL = "https://api.scripture.api.bible/v1"
    private static let freshInterval: TimeInterval = 24 * 60 * 60
    private static let staleInterval: TimeInterval = 30 * 24 * 60 * 60

    static func fetchBibles() async throws -> [BibleSummary] {
        let data = try await cachedRequest(path: "/bibles", cacheKey: "bibles")
        return try JSONDecoder().decode(BibleDataResponse<[BibleSummary]>.self, from: data).data
    }

    static func fetchBooks(bibleId: String) async throws -> [BibleBook] {
        let data = try await cachedRequest(
            path: "/bibles/\(bibleId)/books",
            query: [URLQueryItem(name: "include-chapters", value: "true")],
            cacheKey: "books_\(bibleId)"
        )
        return try JSONDecoder().decode(BibleDataResponse<[BibleBook]>.self, from: data).data
    }

    static func fetchChapter(bibleId: String, chapterId: String) async throws -> BibleChapterContent {
        let data = try await cachedRequest(
            path: "/bibles/\(bibleId)/chapters/\(chapterId)",
            query: [
                URLQueryItem(name: "content-type", value: "text"),
                URLQueryItem(name: "include-verse-numbers", value: "true"),
                URLQueryItem(name: "include-titles", value: "false"),
                URLQueryItem(name: "include-notes", value: "false"),
                URLQueryItem(name: "include-chapter-numbers", value: "false")
            ],
            cacheKey: "chapter_\(bibleId)_\(chapterId)"
        )
        return try JSONDecoder().decode(BibleDataResponse<BibleChapterContent>.self, from: data).data
    }

    static func search(bibleId: String, query: String) async throws -> BibleSearchData {
        let data = try await request(
            path: "/bibles/\(bibleId)/search",
            query: [
                URLQueryItem(name: "query", value: query),
                URLQueryItem(name: "limit", value: "50"),
                URLQueryItem(name: "sort", value: "relevance")
            ]
        )
        return try JSONDecoder().decode(BibleDataResponse<BibleSearchData>.self, from: data).data
    }

    // MARK: - Networking

    private static func request(path: String, query: [URLQueryItem] = []) async throws -> Data {
        let apiKey = Config.allValues["EXPO_PUBLIC_BIBLE_API_KEY"] ?? ""
        guard !apiKey.isEmpty else { throw BibleServiceError.missingKey }

        guard var components = URLComponents(string: baseURL + path) else {
            throw BibleServiceError.badURL
        }
        if !query.isEmpty {
            components.queryItems = query
        }
        guard let url = components.url else { throw BibleServiceError.badURL }

        var urlRequest = URLRequest(url: url)
        urlRequest.setValue(apiKey, forHTTPHeaderField: "api-key")
        urlRequest.setValue("application/json", forHTTPHeaderField: "accept")

        let (data, response) = try await URLSession.shared.data(for: urlRequest)
        guard let http = response as? HTTPURLResponse else { throw BibleServiceError.badURL }
        guard (200..<300).contains(http.statusCode) else {
            throw BibleServiceError.http(http.statusCode)
        }
        return data
    }

    /// Serves from cache when fresh (< 24h); otherwise fetches from the network,
    /// falling back to a stale copy (< 30 days) if the network fails.
    private static func cachedRequest(path: String, query: [URLQueryItem] = [], cacheKey: String) async throws -> Data {
        if let fresh = BibleCache.load(key: cacheKey, maxAge: freshInterval) {
            return fresh
        }
        do {
            let data = try await request(path: path, query: query)
            BibleCache.save(data, key: cacheKey)
            return data
        } catch {
            if let stale = BibleCache.load(key: cacheKey, maxAge: staleInterval) {
                return stale
            }
            throw error
        }
    }
}

/// File-based cache for Bible API payloads in the system Caches directory.
nonisolated enum BibleCache {
    private static var directory: URL {
        let base = FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0]
        let dir = base.appendingPathComponent("BibleCache", isDirectory: true)
        try? FileManager.default.createDirectory(at: dir, withIntermediateDirectories: true)
        return dir
    }

    private static func fileURL(for key: String) -> URL {
        let safe = key.replacingOccurrences(of: "/", with: "_")
        return directory.appendingPathComponent("\(safe).json")
    }

    static func load(key: String, maxAge: TimeInterval) -> Data? {
        let url = fileURL(for: key)
        guard
            let attributes = try? FileManager.default.attributesOfItem(atPath: url.path),
            let modified = attributes[.modificationDate] as? Date,
            Date().timeIntervalSince(modified) < maxAge,
            let data = try? Data(contentsOf: url)
        else { return nil }
        return data
    }

    static func save(_ data: Data, key: String) {
        try? data.write(to: fileURL(for: key), options: .atomic)
    }
}

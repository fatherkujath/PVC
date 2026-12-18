import Foundation

class CacheManager {
    static let shared = CacheManager()

    private var cacheDirectory: URL {
        FileManager.default.urls(for: .cachesDirectory, in: .userDomainMask)[0]
    }

    private let encoder: JSONEncoder = {
        let e = JSONEncoder()
        e.keyEncodingStrategy = .convertToSnakeCase
        e.dateEncodingStrategy = .iso8601
        return e
    }()

    private let decoder: JSONDecoder = {
        let d = JSONDecoder()
        d.keyDecodingStrategy = .convertFromSnakeCase
        d.dateDecodingStrategy = .custom { decoder in
            let container = try decoder.singleValueContainer()
            let str = try container.decode(String.self)

            let isoFull = ISO8601DateFormatter()
            isoFull.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
            if let date = isoFull.date(from: str) { return date }

            let iso = ISO8601DateFormatter()
            iso.formatOptions = [.withInternetDateTime]
            if let date = iso.date(from: str) { return date }

            let dateOnly = DateFormatter()
            dateOnly.dateFormat = "yyyy-MM-dd"
            dateOnly.locale = Locale(identifier: "en_US_POSIX")
            if let date = dateOnly.date(from: str) { return date }

            throw DecodingError.dataCorruptedError(in: container, debugDescription: "Cannot decode date: \(str)")
        }
        return d
    }()

    func saveSermons(_ sermons: [SupabaseSermon]) {
        save(sermons, filename: "sermons_cache.json")
    }

    func loadSermons() -> [SupabaseSermon]? {
        load(filename: "sermons_cache.json")
    }

    func saveEvents(_ pco: [SupabasePCOEvent], manual: [SupabaseEvent]) {
        save(pco, filename: "pco_events_cache.json")
        save(manual, filename: "manual_events_cache.json")
    }

    func loadEvents() -> ([SupabasePCOEvent], [SupabaseEvent])? {
        guard let pco: [SupabasePCOEvent] = load(filename: "pco_events_cache.json"),
              let manual: [SupabaseEvent] = load(filename: "manual_events_cache.json") else {
            return nil
        }
        return (pco, manual)
    }

    private func save<T: Encodable>(_ value: T, filename: String) {
        let url = cacheDirectory.appendingPathComponent(filename)
        do {
            let data = try encoder.encode(value)
            try data.write(to: url, options: .atomic)
        } catch {}
    }

    private func load<T: Decodable>(filename: String) -> T? {
        let url = cacheDirectory.appendingPathComponent(filename)
        guard let data = try? Data(contentsOf: url) else { return nil }
        return try? decoder.decode(T.self, from: data)
    }
}

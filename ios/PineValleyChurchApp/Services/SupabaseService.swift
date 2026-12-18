import Foundation

nonisolated struct SupabaseConfig: Sendable {
    static let fallbackURL = "https://gpvvasnobwxuxgndlamn.supabase.co"
    static let fallbackAnonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdwdnZhc25vYnd4dXhnbmRsYW1uIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzY5NjA4NTYsImV4cCI6MjA5MjUzNjg1Nn0.0-ivD4MkxeuPHLtEGxW-nYJ385Ys_j_rZl2IiUZz7cI"

    static var projectURL: String {
        let configured = MainActor.assumeIsolated { Config.EXPO_PUBLIC_SUPABASE_PROJECT_URL }
        let url = configured.isEmpty ? fallbackURL : configured
        return url.hasSuffix("/") ? String(url.dropLast()) : url
    }
    static var anonKey: String { fallbackAnonKey }
    static var baseURL: String { "\(projectURL)/rest/v1" }

    // External Supabase project hosting sermon notes (managed by the church).
    static let sermonNotesURL = "https://fnqgkpvetvbejtqhnxri.supabase.co"
    static let sermonNotesAnonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZucWdrcHZldHZiZWp0cWhueHJpIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzI4MjU1MTUsImV4cCI6MjA4ODQwMTUxNX0.Ideu1vANZmVkNaFK4yNpt81Oq7jv8KGI3692DmQ1g_E"
    static var sermonNotesBaseURL: String { "\(sermonNotesURL)/rest/v1" }
}

nonisolated enum SupabaseError: Error {
    case invalidURL
    case networkError(Error)
    case decodingError(Error)
    case httpError(Int)
}

class SupabaseService {
    static let shared = SupabaseService()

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

    func fetch<T: Decodable & Sendable>(
        _ endpoint: String,
        query: [String: String] = [:],
        baseURL: String? = nil,
        anonKey: String? = nil
    ) async throws -> [T] {
        let base = baseURL ?? SupabaseConfig.baseURL
        let key = anonKey ?? SupabaseConfig.anonKey
        var components = URLComponents(string: "\(base)/\(endpoint)")
        if !query.isEmpty {
            components?.queryItems = query.map { URLQueryItem(name: $0.key, value: $0.value) }
        }
        guard let url = components?.url else { throw SupabaseError.invalidURL }

        var request = URLRequest(url: url)
        request.setValue(key, forHTTPHeaderField: "apikey")
        request.setValue("Bearer \(key)", forHTTPHeaderField: "Authorization")
        request.setValue("application/json", forHTTPHeaderField: "Accept")

        let (data, response) = try await URLSession.shared.data(for: request)

        if let httpResponse = response as? HTTPURLResponse, !(200...299).contains(httpResponse.statusCode) {
            throw SupabaseError.httpError(httpResponse.statusCode)
        }

        do {
            return try decoder.decode([T].self, from: data)
        } catch {
            throw SupabaseError.decodingError(error)
        }
    }
}

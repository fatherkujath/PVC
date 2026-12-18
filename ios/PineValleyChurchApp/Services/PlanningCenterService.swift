import Foundation

nonisolated enum PlanningCenterError: Error {
    case missingCredentials
    case invalidURL
    case httpError(Int, String?)
    case decodingError(String)
}

class PlanningCenterService {
    static let shared = PlanningCenterService()

    private let decoder: JSONDecoder = {
        let d = JSONDecoder()
        return d
    }()

    private var authHeader: String? {
        let appID = Config.EXPO_PUBLIC_PCO_APP_ID.trimmingCharacters(in: .whitespacesAndNewlines)
        let secret = Config.EXPO_PUBLIC_PCO_SECRET.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !appID.isEmpty, !secret.isEmpty else { return nil }
        let creds = "\(appID):\(secret)"
        guard let data = creds.data(using: .utf8) else { return nil }
        return "Basic \(data.base64EncodedString())"
    }

    func fetchActiveGroups() async throws -> [PCOGroupData] {
        guard let auth = authHeader else {
            throw PlanningCenterError.missingCredentials
        }
        var components = URLComponents(string: "https://api.planningcenteronline.com/groups/v2/groups")
        components?.queryItems = [
            URLQueryItem(name: "per_page", value: "100"),
            URLQueryItem(name: "order", value: "name"),
            URLQueryItem(name: "filter", value: "not_archived")
        ]
        guard let url = components?.url else { throw PlanningCenterError.invalidURL }

        var request = URLRequest(url: url)
        request.timeoutInterval = 20
        request.cachePolicy = .reloadIgnoringLocalCacheData
        request.setValue(auth, forHTTPHeaderField: "Authorization")
        request.setValue("application/json", forHTTPHeaderField: "Accept")

        let (data, response) = try await URLSession.shared.data(for: request)

        if let http = response as? HTTPURLResponse, !(200...299).contains(http.statusCode) {
            let body = String(data: data, encoding: .utf8)
            print("[PCO] HTTP \(http.statusCode): \(body ?? "<no body>")")
            throw PlanningCenterError.httpError(http.statusCode, body)
        }

        do {
            let decoded = try decoder.decode(PCOGroupsResponse.self, from: data)
            print("[PCO] Fetched \(decoded.data.count) groups")
            return decoded.data.filter { $0.attributes.archivedAt == nil }
        } catch {
            print("[PCO] Decoding error: \(error)")
            if let raw = String(data: data, encoding: .utf8) {
                print("[PCO] Raw body prefix: \(raw.prefix(500))")
            }
            throw PlanningCenterError.decodingError(String(describing: error))
        }
    }
}

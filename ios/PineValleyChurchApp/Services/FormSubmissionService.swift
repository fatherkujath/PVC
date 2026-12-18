import Foundation

enum FormSubmissionService {
    enum FormKind {
        case contact
        case prayer

        var path: String {
            switch self {
            case .contact: return "/contact"
            case .prayer: return "/prayer"
            }
        }
    }

    struct Payload: Encodable {
        let name: String
        let email: String
        let phone: String?
        let message: String
        var shareWith: String?

        enum CodingKeys: String, CodingKey {
            case name, email, phone, message
            case shareWith = "share_with"
        }
    }

    /// Payload for the Prayer & Praise form. Both kinds post the same shape;
    /// `kind` tells the backend how to word the email.
    struct PrayerPayload: Encodable {
        let firstName: String
        let lastName: String
        let email: String
        let shareWith: [String]
        let request: String
        let kind: String
    }

    struct Response: Decodable {
        let ok: Bool
        let error: String?
    }

    enum SubmissionError: Error {
        case missingBackendURL
        case badResponse
        case server(String)
    }

    static func submit(kind: FormKind, payload: Payload) async throws {
        try await post(path: kind.path, body: payload)
    }

    /// Submits a prayer request or praise report to the shared prayer endpoint.
    static func submitPrayer(_ payload: PrayerPayload) async throws {
        try await post(path: FormKind.prayer.path, body: payload)
    }

    private static func post<Body: Encodable>(path: String, body: Body) async throws {
        let baseString = Config.EXPO_PUBLIC_RORK_FUNCTIONS_URL
        guard !baseString.isEmpty, let baseURL = URL(string: baseString) else {
            throw SubmissionError.missingBackendURL
        }
        let url = baseURL.appendingPathComponent(path)

        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        request.httpBody = try JSONEncoder().encode(body)
        request.timeoutInterval = 20

        let (data, response) = try await URLSession.shared.data(for: request)
        guard let http = response as? HTTPURLResponse else {
            throw SubmissionError.badResponse
        }
        let decoded = try? JSONDecoder().decode(Response.self, from: data)
        guard (200..<300).contains(http.statusCode), decoded?.ok == true else {
            throw SubmissionError.server(decoded?.error ?? "HTTP \(http.statusCode)")
        }
    }
}

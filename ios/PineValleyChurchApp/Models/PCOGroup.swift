import Foundation

nonisolated struct PCOGroupsResponse: Codable, Sendable {
    let data: [PCOGroupData]
}

nonisolated struct PCOGroupData: Codable, Sendable, Identifiable {
    let id: String
    let attributes: PCOGroupAttributes
}

nonisolated struct PCOGroupAttributes: Codable, Sendable {
    let name: String
    let description: String?
    let schedule: String?
    let locationTypePreference: String?
    let contactEmail: String?
    let memberships_count: Int?
    let archivedAt: String?
    let headerImage: PCOGroupImage?
    let publicChurchCenterWebUrl: String?

    enum CodingKeys: String, CodingKey {
        case name, description, schedule
        case locationTypePreference = "location_type_preference"
        case contactEmail = "contact_email"
        case memberships_count = "memberships_count"
        case archivedAt = "archived_at"
        case headerImage = "header_image"
        case publicChurchCenterWebUrl = "public_church_center_web_url"
    }

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        self.name = (try? c.decode(String.self, forKey: .name)) ?? "Untitled Group"
        self.description = try? c.decode(String.self, forKey: .description)
        self.schedule = try? c.decode(String.self, forKey: .schedule)
        self.locationTypePreference = try? c.decode(String.self, forKey: .locationTypePreference)
        self.contactEmail = try? c.decode(String.self, forKey: .contactEmail)
        self.memberships_count = try? c.decode(Int.self, forKey: .memberships_count)
        self.archivedAt = try? c.decode(String.self, forKey: .archivedAt)
        self.headerImage = try? c.decode(PCOGroupImage.self, forKey: .headerImage)
        self.publicChurchCenterWebUrl = try? c.decode(String.self, forKey: .publicChurchCenterWebUrl)
    }
}

nonisolated struct PCOGroupImage: Codable, Sendable {
    let thumbnail: String?
    let medium: String?
    let original: String?

    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        self.thumbnail = try? c.decode(String.self, forKey: .thumbnail)
        self.medium = try? c.decode(String.self, forKey: .medium)
        self.original = try? c.decode(String.self, forKey: .original)
    }

    enum CodingKeys: String, CodingKey {
        case thumbnail, medium, original
    }
}

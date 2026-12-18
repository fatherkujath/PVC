import Foundation

nonisolated struct SupabaseSermon: Codable, Sendable {
    let id: String
    let title: String
    let speaker: String
    let sermonDate: Date
    let series: String?
    let description: String?
    let videoUrl: String?
    let thumbnailUrl: String?
    let isPublished: Bool?
    let createdAt: Date?
    let updatedAt: Date?
}

/// Row of the church-managed `leadership_members` table.
nonisolated struct SupabaseLeadershipMember: Codable, Sendable {
    let id: String
    let name: String
    let role: String?
    let bio: String?
    let imageUrl: String?
    let section: String?
    let isActive: Bool?
    let sortOrder: Int?
}

/// Row of the church-managed `missionaries` table.
nonisolated struct SupabaseMissionary: Codable, Sendable {
    let id: String
    let name: String
    let description: String?
    let isActive: Bool?
    let sortOrder: Int?
}

nonisolated struct SupabaseEvent: Codable, Sendable {
    let id: String
    let title: String
    let description: String?
    let eventDate: Date?
    let startTime: String?
    let endTime: String?
    let location: String?
    let imageUrl: String?
    let externalLink: String?
    let isPublished: Bool?
    let createdAt: Date?
    let updatedAt: Date?
    let category: String?
    let buttonText: String?
    let sortOrder: Int?
}

nonisolated struct SupabasePCOEvent: Codable, Sendable {
    let id: String
    let pcoId: String?
    let name: String
    let description: String?
    let startsAt: Date?
    let endsAt: Date?
    let location: String?
    let recurrence: String?
    let isPublished: Bool?
    let imageUrl: String?
    let createdAt: Date?
}

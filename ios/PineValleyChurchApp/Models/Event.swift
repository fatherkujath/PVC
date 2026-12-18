import Foundation

nonisolated struct ChurchEvent: Identifiable, Hashable {
    let id: String
    let title: String
    let description: String
    let date: Date
    let endDate: Date?
    let location: String
    let imageURL: String
    let category: EventCategory
    let registrationURL: String?
    let buttonText: String?
}

nonisolated enum EventCategory: String, CaseIterable, Hashable, Sendable {
    case worship = "Worship"
    case service = "Service"
    case fellowship = "Fellowship"
    case men = "Men"
    case women = "Women"
    case youth = "Youth"
    case children = "Children"
    case family = "Family"
    case missions = "Missions"
    case community = "Community"
    case special = "Special"

    static func from(raw: String?) -> EventCategory {
        guard let raw = raw?.lowercased().trimmingCharacters(in: .whitespaces), !raw.isEmpty else {
            return .community
        }
        switch raw {
        case "worship": return .worship
        case "service": return .service
        case "fellowship": return .fellowship
        case "men", "mens", "men's": return .men
        case "women", "womens", "women's", "ladies": return .women
        case "youth", "teens", "students": return .youth
        case "children", "kids", "childrens", "children's": return .children
        case "family", "families": return .family
        case "missions", "mission", "outreach": return .missions
        case "special", "event": return .special
        default: return .community
        }
    }
}

import Foundation

nonisolated struct SmallGroup: Identifiable, Hashable {
    let id: String
    let name: String
    let leader: String
    let description: String
    let meetingDay: String
    let meetingTime: String
    let location: String
    let category: GroupCategory
    let imageURL: String
    let spotsAvailable: Int
}

nonisolated enum GroupCategory: String, CaseIterable, Hashable, Sendable {
    case mens = "Men's"
    case womens = "Women's"
    case couples = "Couples"
    case youngAdults = "Young Adults"
    case mixed = "Mixed"
    case bible = "Bible Study"
}

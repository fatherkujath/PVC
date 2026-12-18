import Foundation

nonisolated struct PrayerRequest: Identifiable, Hashable {
    let id: String
    let authorName: String
    let content: String
    let date: Date
    var prayerCount: Int
    let isAnonymous: Bool
}

import Foundation

nonisolated struct Sermon: Identifiable, Hashable {
    let id: String
    let title: String
    let speaker: String
    let date: Date
    let duration: String
    let seriesName: String
    let description: String
    let imageURL: String
    let videoURL: String?
}

nonisolated struct SermonSeries: Identifiable, Hashable {
    let id: String
    let name: String
    let description: String
    let imageURL: String
    let sermons: [Sermon]
}

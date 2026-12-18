import Foundation

nonisolated struct Ministry: Identifiable, Hashable {
    let id: String
    let name: String
    let icon: String
    let description: String
    let contactInfo: String?
}

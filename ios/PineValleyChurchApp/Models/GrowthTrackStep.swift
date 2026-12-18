import Foundation

nonisolated struct GrowthTrackStep: Identifiable, Hashable {
    let id: String
    let stepNumber: Int
    let title: String
    let description: String
    let icon: String
}

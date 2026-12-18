import Foundation

nonisolated struct StaffMember: Identifiable, Hashable {
    let id: String
    let name: String
    let role: String
    let imageURL: String
    let bio: String
    let email: String?
    let section: String

    init(id: String, name: String, role: String, imageURL: String, bio: String, email: String?, section: String = "Staff") {
        self.id = id
        self.name = name
        self.role = role
        self.imageURL = imageURL
        self.bio = bio
        self.email = email
        self.section = section
    }
}

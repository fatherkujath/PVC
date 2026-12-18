import SwiftUI

struct LeadershipView: View {
    @Environment(ChurchDataViewModel.self) private var viewModel
    @State private var expandedID: String? = "1"

    /// Live rows from the church `leadership_members` table; bundled profiles
    /// remain as fallback while the table is empty or unreachable.
    private var staff: [StaffMember] {
        viewModel.leadershipMembers.isEmpty ? ChurchContent.staff : viewModel.leadershipMembers
    }

    private var sections: [(String, [StaffMember])] {
        let grouped = Dictionary(grouping: staff, by: { $0.section })
        let order = ["Staff", "Church Council"]
        return order.compactMap { key in
            guard let members = grouped[key] else { return nil }
            return (key, members)
        }
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                Text("Meet Our Team")
                    .font(.title3.bold())
                    .padding(.top, 8)

                ForEach(sections, id: \.0) { section in
                    VStack(alignment: .leading, spacing: 12) {
                        Text(section.0)
                            .font(.headline)
                            .foregroundStyle(.secondary)
                            .padding(.horizontal, 20)

                        if section.0 == "Church Council" {
                            Text("Our church council is composed of eight members of the congregation voted on by the membership to oversee the finances and direct the provision of the facilities needed by the church. They provide counsel to the Senior Pastor regarding the major financial commitments of the church. The church council also serves as Elders.")
                                .font(.footnote)
                                .foregroundStyle(.secondary)
                                .padding(.horizontal, 20)
                                .padding(.bottom, 4)
                        }

                        LazyVStack(spacing: 12) {
                            ForEach(section.1) { member in
                                staffCard(member)
                            }
                        }
                        .padding(.horizontal, 20)
                    }
                }
            }
            .padding(.bottom, 32)
        }
        .background(Color(.systemBackground))
        .navigationTitle("Leadership")
    }

    private func staffCard(_ member: StaffMember) -> some View {
        let isExpanded = expandedID == member.id

        return VStack(alignment: .leading, spacing: 12) {
            Button {
                withAnimation(.spring(response: 0.35, dampingFraction: 0.8)) {
                    expandedID = isExpanded ? nil : member.id
                }
            } label: {
                HStack(spacing: 12) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(member.name)
                            .font(.headline)
                            .foregroundStyle(.primary)
                            .multilineTextAlignment(.leading)
                        Text(member.role)
                            .font(member.id == "1" ? .subheadline.weight(.semibold) : .caption.weight(.semibold))
                            .foregroundStyle(Theme.pineLight)
                    }
                    Spacer()
                    Image(systemName: "chevron.down")
                        .font(.subheadline.weight(.semibold))
                        .foregroundStyle(.secondary)
                        .rotationEffect(.degrees(isExpanded ? 180 : 0))
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)

            if isExpanded {
                Text(member.bio)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .lineSpacing(2)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
        .padding(16)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 16))
    }
}

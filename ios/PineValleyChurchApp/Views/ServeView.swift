import SwiftUI

struct ServeView: View {
    private let teams: [ServeTeam] = [
        ServeTeam(id: "1", name: "Worship Team", icon: "music.note", description: "Lead the congregation in worship through music, vocals, and tech.", spotsNeeded: 3),
        ServeTeam(id: "2", name: "Greeting Team", icon: "hand.wave.fill", description: "Be the first friendly face visitors see on Sunday morning.", spotsNeeded: 5),
        ServeTeam(id: "3", name: "Kids Ministry", icon: "figure.and.child.holdinghands", description: "Help create a fun, safe environment for kids to learn about Jesus.", spotsNeeded: 4),
        ServeTeam(id: "4", name: "Youth Ministry", icon: "figure.run", description: "Mentor and walk alongside the next generation of believers.", spotsNeeded: 2),
        ServeTeam(id: "5", name: "Tech Team", icon: "desktopcomputer", description: "Run sound, lighting, and livestream for Sunday services.", spotsNeeded: 2),
        ServeTeam(id: "6", name: "Hospitality", icon: "cup.and.saucer.fill", description: "Prepare coffee, snacks, and create a welcoming environment.", spotsNeeded: 3),
        ServeTeam(id: "7", name: "Outreach", icon: "globe.americas.fill", description: "Serve the Bayfield community through local mission projects.", spotsNeeded: 8),
        ServeTeam(id: "8", name: "Prayer Team", icon: "hands.sparkles.fill", description: "Pray for the church, community, and individuals during services.", spotsNeeded: 6),
    ]

    var body: some View {
        ScrollView {
            VStack(spacing: 20) {
                VStack(spacing: 8) {
                    Text("Use Your Gifts")
                        .font(.title3.bold())
                    Text("God has uniquely gifted you to serve others. Find a team where your gifts can make an impact.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                        .multilineTextAlignment(.center)
                }
                .padding(.horizontal, 20)

                LazyVStack(spacing: 12) {
                    ForEach(teams) { team in
                        serveTeamCard(team)
                    }
                }
                .padding(.horizontal, 20)
                .padding(.bottom, 32)
            }
        }
        .navigationTitle("Serve")
    }

    private func serveTeamCard(_ team: ServeTeam) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 12) {
                Image(systemName: team.icon)
                    .font(.title3)
                    .foregroundStyle(Theme.pineLight)
                    .frame(width: 44, height: 44)
                    .background(Theme.pineLight.opacity(0.12))
                    .clipShape(.rect(cornerRadius: 10))

                VStack(alignment: .leading, spacing: 2) {
                    Text(team.name)
                        .font(.headline)
                    Text("\(team.spotsNeeded) volunteers needed")
                        .font(.caption)
                        .foregroundStyle(Theme.pineLight)
                }

                Spacer()
            }

            Text(team.description)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .lineSpacing(2)

            Button {
            } label: {
                Text("Sign Up")
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(Theme.pineLight)
                    .padding(.horizontal, 20)
                    .padding(.vertical, 8)
                    .background(Theme.pineLight.opacity(0.12))
                    .clipShape(Capsule())
            }
        }
        .padding(16)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 14))
    }
}

nonisolated struct ServeTeam: Identifiable {
    let id: String
    let name: String
    let icon: String
    let description: String
    let spotsNeeded: Int
}

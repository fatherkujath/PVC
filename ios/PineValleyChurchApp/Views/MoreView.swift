import SwiftUI

struct MoreView: View {
    @AppStorage("appearanceMode") private var appearanceMode: AppearanceMode = .system
    @AppStorage("themePalette") private var themePalette: ThemePalette = .forest

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 24) {
                    churchInfoCard

                    VStack(spacing: 2) {
                        NavigationLink(value: MoreDestination.about) {
                            MoreRow(icon: "info.circle.fill", title: "About Us", subtitle: "Our story, vision, and beliefs", color: Theme.pineLight)
                        }
                        NavigationLink(value: MoreDestination.leadership) {
                            MoreRow(icon: "person.crop.rectangle.stack.fill", title: "Leadership", subtitle: "Meet our pastors and staff", color: .green)
                        }
                        NavigationLink(value: MoreDestination.missions) {
                            MoreRow(icon: "globe.americas.fill", title: "Missions", subtitle: "Missionaries we support around the world", color: .mint)
                        }
                        NavigationLink(value: MoreDestination.pvha) {
                            MoreRow(icon: "building.2.fill", title: "PVHA", subtitle: "Pine Valley Heritage Arena project", color: Theme.earthBrown)
                        }
                    }
                    .background(Color(.secondarySystemBackground))
                    .clipShape(.rect(cornerRadius: 16))
                    .padding(.horizontal, 20)

                    VStack(spacing: 2) {
                        NavigationLink(value: MoreDestination.contact) {
                            MoreRow(icon: "bubble.left.and.bubble.right.fill", title: "Get in Touch", subtitle: "Ways to reach us", color: .teal)
                        }
                        Link(destination: URL(string: "https://maps.apple.com/?address=1328+County+Rd+501,Bayfield,CO+81122")!) {
                            MoreRow(icon: "map.fill", title: "Directions", subtitle: "1328 County Rd 501, Bayfield, CO 81122", color: .red)
                        }
                        NavigationLink(value: MoreDestination.socials) {
                            MoreRow(icon: "person.2.wave.2.fill", title: "Follow us on Socials", subtitle: "Facebook, Instagram, and X", color: .blue)
                        }
                    }
                    .background(Color(.secondarySystemBackground))
                    .clipShape(.rect(cornerRadius: 16))
                    .padding(.horizontal, 20)

                    VStack(spacing: 2) {
                        NavigationLink(value: MoreDestination.privacy) {
                            MoreRow(icon: "lock.shield.fill", title: "Privacy Policy", subtitle: "How we handle your information", color: .indigo)
                        }
                        NavigationLink(value: MoreDestination.terms) {
                            MoreRow(icon: "doc.text.fill", title: "Terms of Use", subtitle: "Guidelines for using this app", color: .brown)
                        }
                    }
                    .background(Color(.secondarySystemBackground))
                    .clipShape(.rect(cornerRadius: 16))
                    .padding(.horizontal, 20)

                    appearanceCard

                    VStack(spacing: 8) {
                        Text("Pine Valley Church")
                            .font(.footnote.weight(.semibold))
                        Text("International Church of the Foursquare Gospel")
                            .font(.caption2)
                            .foregroundStyle(.secondary)
                        Text("Know God. Find Freedom. Discover your Purpose. Make a Difference.")
                            .font(.caption2)
                            .foregroundStyle(.tertiary)
                            .multilineTextAlignment(.center)
                    }
                    .padding(.vertical, 16)
                }
                .padding(.bottom, 32)
            }
            .background(Color(.systemGroupedBackground))
            .navigationTitle("More")
            .buttonStyle(.plain)
            .navigationDestination(for: MoreDestination.self) { destination in
                switch destination {
                case .about: AboutView()
                case .leadership: LeadershipView()
                case .missions: MissionsView()
                case .pvha: PVHAView()
                case .contact: ContactView()
                case .socials: SocialsView()
                case .privacy: LegalView(document: .privacy)
                case .terms: LegalView(document: .terms)
                }
            }
        }
    }

    private var appearanceCard: some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack(spacing: 14) {
                Image(systemName: "circle.lefthalf.filled")
                    .font(.body)
                    .foregroundStyle(.white)
                    .frame(width: 32, height: 32)
                    .background(Color.gray)
                    .clipShape(.rect(cornerRadius: 8))
                Text("Appearance")
                    .font(.subheadline.weight(.medium))
                Spacer()
            }

            Picker("Appearance", selection: $appearanceMode) {
                ForEach(AppearanceMode.allCases) { mode in
                    Text(mode.label).tag(mode)
                }
            }
            .pickerStyle(.segmented)

            Divider()

            VStack(alignment: .leading, spacing: 12) {
                Text("Theme Color")
                    .font(.subheadline.weight(.medium))
                Text(themePalette.label)
                    .font(.caption)
                    .foregroundStyle(.secondary)

                HStack(spacing: 12) {
                    ForEach(ThemePalette.allCases) { palette in
                        Button {
                            themePalette = palette
                        } label: {
                            ZStack {
                                Circle()
                                    .fill(palette.pineLight)
                                    .frame(width: 36, height: 36)
                                    .overlay {
                                        Circle()
                                            .strokeBorder(Color.primary.opacity(themePalette == palette ? 0.9 : 0), lineWidth: 2)
                                    }
                                    .overlay(alignment: .bottomTrailing) {
                                        Circle()
                                            .fill(palette.gold)
                                            .frame(width: 12, height: 12)
                                            .overlay {
                                                Circle().strokeBorder(Color(.systemBackground), lineWidth: 1.5)
                                            }
                                    }
                                if themePalette == palette {
                                    Image(systemName: "checkmark")
                                        .font(.caption.weight(.bold))
                                        .foregroundStyle(.white)
                                }
                            }
                            .accessibilityLabel(Text(palette.label))
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
        .padding(16)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 16))
        .padding(.horizontal, 20)
    }

    private var churchInfoCard: some View {
        VStack(spacing: 16) {
            Color(white: 0.12)
                .frame(height: 160)
                .overlay {
                    AsyncImage(url: URL(string: "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800&h=400&fit=crop")) { phase in
                        if let image = phase.image {
                            image.resizable().aspectRatio(contentMode: .fill)
                        }
                    }
                    .allowsHitTesting(false)
                }
                .clipShape(.rect(cornerRadius: 16))
                .overlay {
                    LinearGradient(
                        stops: [.init(color: .clear, location: 0.3), .init(color: .black.opacity(0.7), location: 1.0)],
                        startPoint: .top, endPoint: .bottom
                    )
                    .clipShape(.rect(cornerRadius: 16))
                }
                .overlay(alignment: .bottomLeading) {
                    VStack(alignment: .leading, spacing: 4) {
                        Text("Pine Valley Church")
                            .font(.title3.bold())
                            .foregroundStyle(.white)
                        Text("Bayfield, Colorado · Est. 1996")
                            .font(.caption)
                            .foregroundStyle(.white.opacity(0.8))
                    }
                    .padding(16)
                }
        }
        .padding(.horizontal, 20)
    }
}

nonisolated enum MoreDestination: Hashable {
    case about, leadership, missions, pvha, contact, socials, privacy, terms
}

struct MoreRow: View {
    let icon: String
    let title: String
    let subtitle: String
    let color: Color

    var body: some View {
        HStack(spacing: 14) {
            Image(systemName: icon)
                .font(.body)
                .foregroundStyle(color)
                .frame(width: 32, height: 32)
                .background(color.opacity(0.12))
                .clipShape(.rect(cornerRadius: 8))

            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.subheadline.weight(.medium))
                    .foregroundStyle(.primary)
                Text(subtitle)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }

            Spacer()

            Image(systemName: "chevron.right")
                .font(.caption.weight(.semibold))
                .foregroundStyle(.tertiary)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 14)
    }
}

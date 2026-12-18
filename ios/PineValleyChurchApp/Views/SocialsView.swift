import SwiftUI

struct SocialsView: View {
    var body: some View {
        ScrollView {
            VStack(spacing: 24) {
                VStack(spacing: 8) {
                    Image(systemName: "person.2.wave.2.fill")
                        .font(.system(size: 48))
                        .foregroundStyle(Theme.pineLight)
                    Text("Follow us on Socials")
                        .font(.title2.bold())
                    Text("Stay connected with Pine Valley Church")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                        .multilineTextAlignment(.center)
                }
                .padding(.top, 8)

                VStack(spacing: 14) {
                    socialButton(
                        title: "Facebook",
                        subtitle: "Pine Valley Church",
                        icon: "f.square.fill",
                        color: Color(red: 0.23, green: 0.35, blue: 0.60),
                        url: "https://www.facebook.com/pinevalleychurch"
                    )
                    socialButton(
                        title: "Instagram",
                        subtitle: "@pinevalleychurch",
                        icon: "camera.fill",
                        color: Color(red: 0.83, green: 0.25, blue: 0.47),
                        url: "https://www.instagram.com/pinevalleychurch"
                    )
                    socialButton(
                        title: "X",
                        subtitle: "Follow us on X",
                        icon: "xmark",
                        color: .black,
                        url: "https://x.com/pinevalleychrch"
                    )
                }
                .padding(.horizontal, 20)
            }
            .padding(.bottom, 40)
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle("Socials")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func socialButton(title: String, subtitle: String, icon: String, color: Color, url: String) -> some View {
        Link(destination: URL(string: url)!) {
            HStack(spacing: 16) {
                Image(systemName: icon)
                    .font(.title2.weight(.semibold))
                    .foregroundStyle(.white)
                    .frame(width: 48, height: 48)
                    .background(color)
                    .clipShape(.rect(cornerRadius: 12))

                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.headline)
                        .foregroundStyle(.primary)
                    Text(subtitle)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }

                Spacer()

                Image(systemName: "arrow.up.right")
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(.tertiary)
            }
            .padding(16)
            .background(Color(.secondarySystemBackground))
            .clipShape(.rect(cornerRadius: 16))
        }
        .buttonStyle(.plain)
    }
}

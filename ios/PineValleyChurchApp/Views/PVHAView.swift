import SwiftUI

struct PVHAView: View {
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 24) {
                Color(white: 0.95)
                    .frame(height: 200)
                    .overlay {
                        Image("PVHAHero")
                            .resizable()
                            .aspectRatio(contentMode: .fill)
                            .allowsHitTesting(false)
                    }
                    .clipShape(.rect(cornerRadius: 16))
                    .overlay {
                        LinearGradient(colors: [.black.opacity(0.0), .black.opacity(0.55)], startPoint: .top, endPoint: .bottom)
                            .clipShape(.rect(cornerRadius: 16))
                    }
                    .overlay(alignment: .bottomLeading) {
                        VStack(alignment: .leading, spacing: 4) {
                            Text("Pine Valley Heritage Arena")
                                .font(.title2.bold())
                                .foregroundStyle(.white)
                            Text("Building a Legacy for the Next Generation")
                                .font(.caption)
                                .foregroundStyle(.white.opacity(0.8))
                        }
                        .padding(16)
                    }
                    .padding(.horizontal, 20)

                VStack(alignment: .leading, spacing: 16) {
                    Text("God has given us a dream of building an indoor event center with the purpose of:")
                        .font(.body)
                        .foregroundStyle(.secondary)
                        .lineSpacing(3)

                    VStack(alignment: .leading, spacing: 12) {
                        purposeRow(number: 1, text: "Bringing people closer to Jesus by experiencing God's presence in a non-traditional way")
                        purposeRow(number: 2, text: "Passing the community's western heritage from generation to generation")
                        purposeRow(number: 3, text: "Blessing the community through the creation of a local event center")
                        purposeRow(number: 4, text: "Helping fund different ministry projects around the world through hosting events")
                    }

                    Text("We are currently in the fundraising stage and believe God has asked us to build this debt-free.")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                        .lineSpacing(3)
                        .padding(.top, 4)

                    Link(destination: URL(string: "https://pvha.com")!) {
                        HStack {
                            Text("Learn More at pvha.com")
                                .font(.headline)
                            Image(systemName: "arrow.up.right")
                                .font(.subheadline.weight(.semibold))
                        }
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 16)
                        .background(Theme.pineLight)
                        .clipShape(.rect(cornerRadius: 14))
                    }
                    .padding(.top, 8)
                }
                .padding(.horizontal, 20)
            }
            .padding(.bottom, 40)
        }
        .background(Color(.systemBackground))
        .navigationTitle("PVHA")
    }

    private func purposeRow(number: Int, text: String) -> some View {
        HStack(alignment: .top, spacing: 12) {
            ZStack {
                Circle()
                    .fill(Theme.pineLight)
                    .frame(width: 28, height: 28)
                Text("\(number)")
                    .font(.caption.weight(.bold))
                    .foregroundStyle(.white)
            }

            Text(text)
                .font(.subheadline)
                .foregroundStyle(.primary)
                .lineSpacing(2)
        }
    }
}

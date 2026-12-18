import SwiftUI

struct MissionsView: View {
    @Environment(ChurchDataViewModel.self) private var viewModel

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                Text("Our Missionaries")
                    .font(.title3.bold())
                    .frame(maxWidth: .infinity)
                    .padding(.top, 8)

                Text("Pine Valley Church supports these workers and ministries at home and around the world. Keep them in your prayers.")
                    .font(.footnote)
                    .foregroundStyle(.secondary)
                    .multilineTextAlignment(.center)
                    .frame(maxWidth: .infinity)

                if viewModel.missionaries.isEmpty {
                    VStack(spacing: 10) {
                        Image(systemName: "globe.americas.fill")
                            .font(.largeTitle)
                            .foregroundStyle(.secondary)
                        Text("Mission updates are coming soon. Check back shortly.")
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 40)
                } else {
                    ForEach(viewModel.missionaries) { missionary in
                        missionaryCard(missionary)
                    }
                }
            }
            .padding(.horizontal, 20)
            .padding(.bottom, 32)
        }
        .background(Color(.systemBackground))
        .navigationTitle("Missions")
        .navigationBarTitleDisplayMode(.inline)
    }

    private func missionaryCard(_ missionary: Missionary) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(missionary.name)
                .font(.headline)
                .foregroundStyle(Theme.pineLight)

            if !missionary.blurb.isEmpty {
                Text(missionary.blurb)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .lineSpacing(2)
                    .fixedSize(horizontal: false, vertical: true)
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 16))
    }
}

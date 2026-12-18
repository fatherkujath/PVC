import SwiftUI

struct MinistriesView: View {
    private let ministries = ChurchContent.ministries

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 20) {
                    VStack(spacing: 6) {
                        Text("Get Involved")
                            .font(.title3.bold())
                        Text("There are many ways to serve and connect at Pine Valley Church. Find a ministry that fits your gifts and passions.")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                            .multilineTextAlignment(.center)
                    }
                    .padding(.horizontal, 20)
                    .padding(.top, 4)

                    LazyVStack(spacing: 12) {
                        ForEach(ministries) { ministry in
                            ministryCard(ministry)
                        }
                    }
                    .padding(.horizontal, 20)
                    .padding(.bottom, 32)
                }
            }
            .background(Color(.systemBackground))
            .navigationTitle("Ministries")
        }
    }

    private func ministryCard(_ ministry: Ministry) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 12) {
                Image(systemName: ministry.icon)
                    .font(.title3)
                    .foregroundStyle(Theme.pineLight)
                    .frame(width: 44, height: 44)
                    .background(Theme.pineLight.opacity(0.12))
                    .clipShape(.rect(cornerRadius: 10))

                Text(ministry.name)
                    .font(.headline)

                Spacer()
            }

            Text(ministry.description)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .lineSpacing(2)

            if let contact = ministry.contactInfo {
                Label(contact, systemImage: "phone.fill")
                    .font(.caption)
                    .foregroundStyle(Theme.pineLight)
            }
        }
        .padding(16)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 14))
    }
}

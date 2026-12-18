import SwiftUI

struct PrayerView: View {
    @State private var requests: [PrayerRequest] = []
    @State private var showPrayerPraise: Bool = false

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                VStack(spacing: 8) {
                    Text("Pray for One Another")
                        .font(.title3.bold())
                    Text("\"Therefore confess your sins to each other and pray for each other so that you may be healed.\" — James 5:16")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                        .multilineTextAlignment(.center)
                        .italic()
                    Text("Our prayer team at Pine Valley Church is committed to lifting up every request. You are not alone.")
                        .font(.caption)
                        .foregroundStyle(.tertiary)
                        .multilineTextAlignment(.center)
                }
                .padding(.horizontal, 20)
                .padding(.top, 8)

                if requests.isEmpty {
                    VStack(spacing: 10) {
                        Image(systemName: "hands.sparkles.fill")
                            .font(.system(size: 36))
                            .foregroundStyle(Theme.pineLight.opacity(0.6))
                        Text("No prayer requests yet")
                            .font(.subheadline.weight(.semibold))
                        Text("Requests shared by the church family will appear here. Tap + to submit one — our prayer team prays over every request.")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 40)
                    .padding(.horizontal, 20)
                    .background(Color(.secondarySystemBackground))
                    .clipShape(.rect(cornerRadius: 14))
                    .padding(.horizontal, 20)
                } else {
                    LazyVStack(spacing: 12) {
                        ForEach($requests) { $request in
                            PrayerRequestCard(request: $request)
                        }
                    }
                    .padding(.horizontal, 20)
                }
            }
            .padding(.bottom, 32)
        }
        .navigationTitle("Prayer")
        .toolbar {
            ToolbarItem(placement: .primaryAction) {
                Button {
                    showPrayerPraise = true
                } label: {
                    Image(systemName: "plus.circle.fill")
                        .foregroundStyle(Theme.pineLight)
                }
            }
        }
        .prayerPraiseFlow(isPresented: $showPrayerPraise)
    }
}

struct PrayerRequestCard: View {
    @Binding var request: PrayerRequest

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack {
                Text(request.isAnonymous ? "Anonymous" : request.authorName)
                    .font(.subheadline.weight(.semibold))
                Spacer()
                Text(request.date, format: .relative(presentation: .named))
                    .font(.caption2)
                    .foregroundStyle(.tertiary)
            }

            Text(request.content)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .lineSpacing(2)

            HStack {
                Button {
                    withAnimation(.snappy) {
                        request.prayerCount += 1
                    }
                } label: {
                    Label("\(request.prayerCount) Praying", systemImage: "hands.sparkles.fill")
                        .font(.caption.weight(.medium))
                        .foregroundStyle(Theme.pineLight)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 6)
                        .background(Theme.pineLight.opacity(0.1))
                        .clipShape(Capsule())
                }
                .sensoryFeedback(.impact(flexibility: .soft), trigger: request.prayerCount)

                Spacer()
            }
        }
        .padding(16)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 14))
    }
}

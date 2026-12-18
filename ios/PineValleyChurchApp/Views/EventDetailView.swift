import SwiftUI

struct EventDetailView: View {
    let event: ChurchEvent

    var body: some View {
        ScrollView {
            VStack(spacing: 0) {
                Color(.secondarySystemBackground)
                    .frame(height: 240)
                    .overlay {
                        AsyncImage(url: URL(string: event.imageURL)) { phase in
                            if let image = phase.image {
                                image.resizable().aspectRatio(contentMode: .fill)
                            }
                        }
                        .allowsHitTesting(false)
                    }
                    .clipped()

                VStack(alignment: .leading, spacing: 16) {
                    Text(event.category.rawValue.uppercased())
                        .font(.caption.weight(.bold))
                        .tracking(1.2)
                        .foregroundStyle(Theme.pineLight)

                    Text(event.title)
                        .font(.title.bold())

                    VStack(alignment: .leading, spacing: 12) {
                        Label {
                            Text(event.date, format: .dateTime.weekday(.wide).month(.wide).day().year())
                        } icon: {
                            Image(systemName: "calendar")
                                .foregroundStyle(Theme.pineLight)
                        }
                        .font(.subheadline)

                        Label {
                            Text(event.date, format: .dateTime.hour().minute())
                        } icon: {
                            Image(systemName: "clock")
                                .foregroundStyle(Theme.pineLight)
                        }
                        .font(.subheadline)

                        Label {
                            Text(event.location)
                        } icon: {
                            Image(systemName: "mappin.and.ellipse")
                                .foregroundStyle(Theme.pineLight)
                        }
                        .font(.subheadline)
                    }
                    .foregroundStyle(.secondary)

                    Divider()

                    Text(event.description)
                        .font(.body)
                        .lineSpacing(4)

                    if let url = event.registrationURL, let registrationURL = URL(string: url) {
                        Link(destination: registrationURL) {
                            Text(event.buttonText?.capitalized ?? "Register Now")
                                .font(.headline)
                                .foregroundStyle(.white)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 16)
                                .background(Theme.pineLight)
                                .clipShape(.rect(cornerRadius: 14))
                        }
                        .padding(.top, 8)
                    }

                    Button {
                    } label: {
                        Label("Add to Calendar", systemImage: "calendar.badge.plus")
                            .font(.subheadline.weight(.semibold))
                            .foregroundStyle(Theme.pineLight)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 14)
                            .background(Theme.pineLight.opacity(0.12))
                            .clipShape(.rect(cornerRadius: 14))
                    }
                }
                .padding(20)
            }
        }
        .navigationTitle(event.title)
        .navigationBarTitleDisplayMode(.inline)
    }
}

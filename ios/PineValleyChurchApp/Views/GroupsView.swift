import SwiftUI

struct GroupsView: View {
    @State private var viewModel = GroupsViewModel()

    var body: some View {
        ScrollView {
            VStack(spacing: 20) {
                VStack(spacing: 8) {
                    Text("Find Your People")
                        .font(.title3.bold())
                    Text("Small groups are where real life-change happens. Join a group and grow alongside others in your faith journey.")
                        .font(.caption)
                        .foregroundStyle(.secondary)
                        .multilineTextAlignment(.center)
                }
                .padding(.horizontal, 20)
                .padding(.top, 8)

                if viewModel.isLoading && viewModel.groups.isEmpty {
                    ProgressView()
                        .padding(.top, 40)
                } else if let error = viewModel.errorMessage, viewModel.groups.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "exclamationmark.triangle")
                            .font(.largeTitle)
                            .foregroundStyle(.secondary)
                        Text(error)
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                            .multilineTextAlignment(.center)
                        Button("Try Again") {
                            Task { await viewModel.load() }
                        }
                        .buttonStyle(.bordered)
                        .tint(Theme.pineLight)
                    }
                    .padding(.horizontal, 40)
                    .padding(.top, 40)
                } else if viewModel.groups.isEmpty {
                    VStack(spacing: 12) {
                        Image(systemName: "person.3")
                            .font(.largeTitle)
                            .foregroundStyle(.secondary)
                        Text("No active groups right now.")
                            .font(.subheadline)
                            .foregroundStyle(.secondary)
                    }
                    .padding(.top, 40)
                } else {
                    LazyVStack(spacing: 14) {
                        ForEach(viewModel.groups) { group in
                            PCOGroupCard(group: group)
                        }
                    }
                    .padding(.horizontal, 20)
                    .padding(.bottom, 32)
                }
            }
        }
        .navigationTitle("Groups")
        .task { await viewModel.loadIfNeeded() }
        .refreshable { await viewModel.load() }
    }
}

struct PCOGroupCard: View {
    let group: PCOGroupData
    @State private var showDetail: Bool = false

    private var imageURL: String? {
        group.attributes.headerImage?.medium ?? group.attributes.headerImage?.original ?? group.attributes.headerImage?.thumbnail
    }

    var body: some View {
        Button {
            showDetail = true
        } label: {
            HStack(spacing: 14) {
                Color(.tertiarySystemBackground)
                    .frame(width: 80, height: 80)
                    .overlay {
                        if let urlString = imageURL, let url = URL(string: urlString) {
                            AsyncImage(url: url) { phase in
                                if let image = phase.image {
                                    image.resizable().aspectRatio(contentMode: .fill)
                                } else {
                                    Image(systemName: "person.3.fill")
                                        .font(.title2)
                                        .foregroundStyle(Theme.pineLight)
                                }
                            }
                            .allowsHitTesting(false)
                        } else {
                            Image(systemName: "person.3.fill")
                                .font(.title2)
                                .foregroundStyle(Theme.pineLight)
                        }
                    }
                    .clipShape(.rect(cornerRadius: 12))

                VStack(alignment: .leading, spacing: 4) {
                    Text(group.attributes.name)
                        .font(.headline)
                        .foregroundStyle(.primary)
                        .multilineTextAlignment(.leading)

                    if let schedule = group.attributes.schedule, !schedule.isEmpty {
                        Label(schedule, systemImage: "calendar")
                            .font(.caption2)
                            .foregroundStyle(.secondary)
                            .lineLimit(2)
                            .multilineTextAlignment(.leading)
                    }

                    if let count = group.attributes.memberships_count, count > 0 {
                        Text("\(count) member\(count == 1 ? "" : "s")")
                            .font(.caption2.weight(.semibold))
                            .foregroundStyle(Theme.pineLight)
                    }
                }

                Spacer(minLength: 8)

                Image(systemName: "chevron.right")
                    .font(.caption.weight(.semibold))
                    .foregroundStyle(.tertiary)
            }
            .padding(14)
            .background(Color(.secondarySystemBackground))
            .clipShape(.rect(cornerRadius: 14))
        }
        .buttonStyle(.plain)
        .sheet(isPresented: $showDetail) {
            PCOGroupDetailSheet(group: group)
        }
    }
}

private func htmlToPlainText(_ html: String) -> String {
    guard let data = html.data(using: .utf8) else { return html }
    let options: [NSAttributedString.DocumentReadingOptionKey: Any] = [
        .documentType: NSAttributedString.DocumentType.html,
        .characterEncoding: String.Encoding.utf8.rawValue
    ]
    if let attributed = try? NSAttributedString(data: data, options: options, documentAttributes: nil) {
        return attributed.string
            .trimmingCharacters(in: .whitespacesAndNewlines)
            .replacingOccurrences(of: "\n\n\n", with: "\n\n")
    }
    return html
}

struct PCOGroupDetailSheet: View {
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL
    let group: PCOGroupData

    private var imageURL: String? {
        group.attributes.headerImage?.original ?? group.attributes.headerImage?.medium
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 20) {
                    Color(.secondarySystemBackground)
                        .frame(height: 200)
                        .overlay {
                            if let urlString = imageURL, let url = URL(string: urlString) {
                                AsyncImage(url: url) { phase in
                                    if let image = phase.image {
                                        image.resizable().aspectRatio(contentMode: .fill)
                                    } else {
                                        Image(systemName: "person.3.fill")
                                            .font(.system(size: 48))
                                            .foregroundStyle(Theme.pineLight)
                                    }
                                }
                                .allowsHitTesting(false)
                            } else {
                                Image(systemName: "person.3.fill")
                                    .font(.system(size: 48))
                                    .foregroundStyle(Theme.pineLight)
                            }
                        }
                        .clipShape(.rect(cornerRadius: 16))

                    Text(group.attributes.name)
                        .font(.title2.bold())

                    if let description = group.attributes.description, !description.isEmpty {
                        Text(htmlToPlainText(description))
                            .font(.body)
                            .lineSpacing(3)
                    }

                    VStack(alignment: .leading, spacing: 12) {
                        if let schedule = group.attributes.schedule, !schedule.isEmpty {
                            Label(schedule, systemImage: "calendar")
                        }
                        if let location = group.attributes.locationTypePreference, !location.isEmpty {
                            Label(location.capitalized, systemImage: "mappin.and.ellipse")
                        }
                        if let count = group.attributes.memberships_count {
                            Label("\(count) member\(count == 1 ? "" : "s")", systemImage: "person.2.fill")
                        }
                    }
                    .font(.subheadline)
                    .foregroundStyle(.secondary)

                    if let urlString = group.attributes.publicChurchCenterWebUrl, let url = URL(string: urlString) {
                        Button {
                            openURL(url)
                        } label: {
                            HStack {
                                Text("Join This Group")
                                Image(systemName: "arrow.up.right")
                            }
                            .font(.headline)
                            .foregroundStyle(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 16)
                            .background(Theme.pineLight)
                            .clipShape(.rect(cornerRadius: 14))
                        }
                    } else if let email = group.attributes.contactEmail, !email.isEmpty,
                              let url = URL(string: "mailto:\(email)") {
                        Button {
                            openURL(url)
                        } label: {
                            HStack {
                                Image(systemName: "envelope.fill")
                                Text("Contact Leader")
                            }
                            .font(.headline)
                            .foregroundStyle(.white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 16)
                            .background(Theme.pineLight)
                            .clipShape(.rect(cornerRadius: 14))
                        }
                    }
                }
                .padding(20)
            }
            .navigationTitle("Group Details")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button { dismiss() } label: {
                        Image(systemName: "xmark.circle.fill")
                            .foregroundStyle(.secondary)
                    }
                }
            }
        }
    }
}

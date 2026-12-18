import SwiftUI

/// Sermon Notes home: "This Week" card driven by the live-page matching
/// logic, a browse-by-month archive of published notes from the church
/// `sermon_notes` table, and the user's own saved notes.
struct SermonNotesView: View {
    private let store = SermonNotesStore.shared

    /// Published notes grouped by month/year, newest month first.
    private var monthGroups: [(month: String, rows: [SermonNoteRow])] {
        Dictionary(grouping: store.publishedNotes) { $0.monthKey }
            .map { (month: $0.key, rows: $0.value.sorted { $0.date > $1.date }) }
            .sorted { lhs, rhs in
                guard let l = lhs.rows.first, let r = rhs.rows.first else { return false }
                return l.date > r.date
            }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 28) {
                thisWeekSection
                archiveSection
                myNotesSection
            }
            .padding(.vertical, 20)
            .padding(.bottom, 24)
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle("Sermon Notes")
        .refreshable { await store.refresh() }
        .navigationDestination(for: SermonNoteRef.self) { ref in
            if let idx = store.notes.firstIndex(where: { $0.id == ref.id }) {
                SermonNoteEditorView(
                    note: Binding(
                        get: { store.notes[idx] },
                        set: { store.upsert($0) }
                    ),
                    onDelete: { store.delete(id: ref.id) }
                )
            }
        }
        .navigationDestination(for: SermonNoteArchiveRef.self) { ref in
            if let row = store.publishedNotes.first(where: { $0.id == ref.id }) {
                SermonNoteDetailView(row: row)
            }
        }
    }

    // MARK: - This Week

    private var thisWeekSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader("This Week's Notes", icon: "sparkles")

            if let current = store.contextPublishedNote {
                NavigationLink(value: SermonNoteArchiveRef(id: current.id)) {
                    thisWeekCard(current)
                }
                .buttonStyle(.plain)
                .padding(.horizontal, 20)
            } else if store.isLoadingRemote && store.publishedNotes.isEmpty {
                ProgressView("Loading sermon notes…")
                    .frame(maxWidth: .infinity)
                    .padding(20)
                    .background(Color(.secondarySystemBackground))
                    .clipShape(.rect(cornerRadius: 16))
                    .padding(.horizontal, 20)
            } else {
                Text("No sermon notes available.")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(20)
                    .background(Color(.secondarySystemBackground))
                    .clipShape(.rect(cornerRadius: 16))
                    .padding(.horizontal, 20)
            }
        }
    }

    private func thisWeekCard(_ row: SermonNoteRow) -> some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack {
                Text(row.formattedDate)
                    .font(.caption.weight(.semibold))
                    .foregroundStyle(.white.opacity(0.85))
                    .padding(.horizontal, 10)
                    .padding(.vertical, 4)
                    .background(Color.white.opacity(0.18))
                    .clipShape(.capsule)
                Spacer()
                if row.hasBlanks {
                    notesBadge(onDark: true)
                }
                Image(systemName: "chevron.right")
                    .font(.caption.weight(.bold))
                    .foregroundStyle(.white.opacity(0.7))
            }

            VStack(alignment: .leading, spacing: 6) {
                Text(row.title.isEmpty ? "Untitled Sermon" : row.title)
                    .font(.title2.bold())
                    .fontDesign(.serif)
                    .foregroundStyle(.white)
                    .fixedSize(horizontal: false, vertical: true)
                if !row.speaker.isEmpty {
                    Text(row.speaker)
                        .font(.subheadline)
                        .foregroundStyle(.white.opacity(0.85))
                }
            }

            if !row.scriptureSummary.isEmpty {
                HStack(alignment: .top, spacing: 8) {
                    Image(systemName: "book.fill")
                        .font(.caption)
                    Text(row.scriptureSummary)
                        .font(.subheadline.weight(.medium))
                        .fixedSize(horizontal: false, vertical: true)
                }
                .foregroundStyle(.white.opacity(0.9))
                .padding(.horizontal, 12)
                .padding(.vertical, 8)
                .background(Color.white.opacity(0.15))
                .clipShape(.rect(cornerRadius: 10))
            }

            HStack(spacing: 6) {
                Image(systemName: "doc.text")
                    .font(.caption2)
                Text("Tap to open notes")
                    .font(.caption.weight(.medium))
            }
            .foregroundStyle(.white.opacity(0.85))
            .padding(.top, 4)
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(
            LinearGradient(
                colors: [Theme.navy, Theme.navyDeep],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        )
        .clipShape(.rect(cornerRadius: 20))
        .shadow(color: Theme.navy.opacity(0.25), radius: 12, y: 6)
    }

    private func notesBadge(onDark: Bool) -> some View {
        HStack(spacing: 4) {
            Image(systemName: "pencil.line")
                .font(.caption2.weight(.bold))
            Text("Notes")
                .font(.caption2.weight(.bold))
                .tracking(0.5)
        }
        .foregroundStyle(onDark ? Theme.navyDeep : Theme.navy)
        .padding(.horizontal, 8)
        .padding(.vertical, 4)
        .background(Theme.gold)
        .clipShape(.capsule)
    }

    // MARK: - Archive (browse by month)

    private var archiveSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader("Browse by Month", icon: "books.vertical.fill")

            if store.publishedNotes.isEmpty {
                if let error = store.remoteError, !store.isLoadingRemote {
                    VStack(alignment: .leading, spacing: 6) {
                        Text("Couldn't load sermon notes.")
                            .font(.subheadline.weight(.medium))
                        Text("Pull down to try again.")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(20)
                    .background(Color(.secondarySystemBackground))
                    .clipShape(.rect(cornerRadius: 16))
                    .padding(.horizontal, 20)
                } else if store.isLoadingRemote {
                    ProgressView()
                        .frame(maxWidth: .infinity)
                        .padding(20)
                        .background(Color(.secondarySystemBackground))
                        .clipShape(.rect(cornerRadius: 16))
                        .padding(.horizontal, 20)
                }
            } else {
                ForEach(monthGroups, id: \.month) { group in
                    VStack(alignment: .leading, spacing: 10) {
                        Text(group.month)
                            .font(.subheadline.weight(.bold))
                            .fontDesign(.serif)
                            .foregroundStyle(Theme.navyText)
                            .padding(.horizontal, 20)

                        VStack(spacing: 10) {
                            ForEach(group.rows) { row in
                                NavigationLink(value: SermonNoteArchiveRef(id: row.id)) {
                                    archiveCard(row)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(.horizontal, 20)
                    }
                }
            }
        }
    }

    private func archiveCard(_ row: SermonNoteRow) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(alignment: .firstTextBaseline) {
                Text(row.title.isEmpty ? "Untitled Sermon" : row.title)
                    .font(.headline)
                    .fontDesign(.serif)
                    .foregroundStyle(.primary)
                    .fixedSize(horizontal: false, vertical: true)
                Spacer(minLength: 8)
                if row.hasBlanks {
                    notesBadge(onDark: false)
                }
            }

            Text([row.speaker, row.formattedDate].filter { !$0.isEmpty }.joined(separator: " · "))
                .font(.caption)
                .foregroundStyle(.secondary)

            if !row.scriptureSummary.isEmpty {
                HStack(alignment: .top, spacing: 6) {
                    Image(systemName: "book")
                        .font(.caption2)
                        .foregroundStyle(Theme.navyText)
                    Text(row.scriptureSummary)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                        .fixedSize(horizontal: false, vertical: true)
                }
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 16))
    }

    // MARK: - My Notes (local)

    private var myNotesSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader("My Notes", icon: "square.and.pencil")

            if store.pastNotes.isEmpty {
                Text("Notes you take during a sermon will appear here.")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(20)
                    .background(Color(.secondarySystemBackground))
                    .clipShape(.rect(cornerRadius: 16))
                    .padding(.horizontal, 20)
            } else {
                VStack(spacing: 2) {
                    ForEach(store.pastNotes) { note in
                        NavigationLink(value: SermonNoteRef(id: note.id)) {
                            myNoteRow(note)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .background(Color(.secondarySystemBackground))
                .clipShape(.rect(cornerRadius: 16))
                .padding(.horizontal, 20)
            }
        }
    }

    private func myNoteRow(_ note: SermonNote) -> some View {
        HStack(spacing: 14) {
            VStack(spacing: 0) {
                Text(note.date.formatted(.dateTime.month(.abbreviated)))
                    .font(.caption2.weight(.semibold))
                    .foregroundStyle(Theme.navyText)
                Text(note.date.formatted(.dateTime.day()))
                    .font(.title3.bold())
                    .foregroundStyle(.primary)
            }
            .frame(width: 46, height: 46)
            .background(Theme.gold.opacity(0.14))
            .clipShape(.rect(cornerRadius: 10))

            VStack(alignment: .leading, spacing: 2) {
                Text(note.title.isEmpty ? "Untitled Sermon" : note.title)
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(.primary)
                    .lineLimit(1)
                HStack(spacing: 6) {
                    if !note.speaker.isEmpty {
                        Text(note.speaker)
                    }
                    if !note.scriptureSummary.isEmpty {
                        Text("·")
                        Text(note.scriptureSummary)
                    }
                }
                .font(.caption)
                .foregroundStyle(.secondary)
                .lineLimit(1)
            }

            Spacer()

            Image(systemName: "chevron.right")
                .font(.caption.weight(.semibold))
                .foregroundStyle(.tertiary)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
    }

    private func sectionHeader(_ title: String, icon: String) -> some View {
        HStack(spacing: 8) {
            Image(systemName: icon)
                .font(.footnote.weight(.semibold))
                .foregroundStyle(Theme.gold)
            Text(title)
                .font(.headline)
                .foregroundStyle(.primary)
        }
        .padding(.horizontal, 20)
    }
}

nonisolated struct SermonNoteRef: Hashable {
    let id: String
}

nonisolated struct SermonNoteArchiveRef: Hashable {
    let id: String
}

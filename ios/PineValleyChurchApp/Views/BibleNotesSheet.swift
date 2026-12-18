import SwiftUI

/// Quick sermon-notes panel presented over the Bible reader.
/// Reads and writes the same local `SermonNotesStore` used by the
/// Sermon Notes section on the Media tab, editing the note linked to the
/// currently active sermon video so both entry points stay in sync.
struct BibleNotesSheet: View {
    @Environment(\.dismiss) private var dismiss

    private let store = SermonNotesStore.shared
    @State private var noteText: String = ""
    @State private var loadedNoteId: String?
    @State private var hasLoaded: Bool = false
    @State private var savedFlash: Bool = false
    @State private var saveTask: Task<Void, Never>?
    @FocusState private var editorFocused: Bool

    private var activeNote: SermonNote? {
        if let id = loadedNoteId {
            return store.notes.first(where: { $0.id == id })
        }
        return store.contextNote
    }

    var body: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 14) {
                noteHeader
                editorCard
                footerHint
            }
            .padding(.horizontal, 20)
            .padding(.top, 16)
            .padding(.bottom, 12)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
            .background(Color(.systemGroupedBackground))
            .navigationTitle("Sermon Notes")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    if savedFlash {
                        HStack(spacing: 4) {
                            Image(systemName: "checkmark.circle.fill")
                            Text("Saved")
                        }
                        .font(.caption.weight(.medium))
                        .foregroundStyle(.secondary)
                        .transition(.opacity)
                    }
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button {
                        dismiss()
                    } label: {
                        Text("Done")
                            .font(.body.weight(.semibold))
                            .foregroundStyle(Theme.pineLight)
                    }
                }
            }
        }
        .onAppear { loadIfNeeded() }
        .onChange(of: store.contextNote?.id) { _, newId in
            adoptContextNote(newId)
        }
        .onChange(of: noteText) { _, _ in
            scheduleSave()
        }
        .onDisappear {
            saveTask?.cancel()
            saveNow()
        }
    }

    // MARK: - Sections

    @ViewBuilder
    private var noteHeader: some View {
        if let note = activeNote {
            VStack(alignment: .leading, spacing: 4) {
                Text(note.title.isEmpty ? "Sermon Notes" : note.title)
                    .font(.headline)
                    .lineLimit(1)
                HStack(spacing: 6) {
                    Text(note.date.formatted(date: .abbreviated, time: .omitted))
                    if !note.speaker.isEmpty {
                        Text("·")
                        Text(note.speaker)
                    }
                }
                .font(.caption)
                .foregroundStyle(.secondary)
                .lineLimit(1)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        } else if let video = store.contextVideo {
            VStack(alignment: .leading, spacing: 4) {
                Text(video.title.isEmpty ? "Sermon Notes" : video.title)
                    .font(.headline)
                    .lineLimit(1)
                Text(video.publishedAt.formatted(date: .abbreviated, time: .omitted))
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        }
    }

    private var editorCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 8) {
                Image(systemName: "pencil.and.scribble")
                    .foregroundStyle(Theme.earthBrown)
                Text("Personal Notes")
                    .font(.subheadline.weight(.semibold))
            }
            ZStack(alignment: .topLeading) {
                if noteText.isEmpty {
                    Text("What is God saying to you?")
                        .font(.body)
                        .foregroundStyle(.tertiary)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 12)
                }
                TextEditor(text: $noteText)
                    .font(.body)
                    .scrollContentBackground(.hidden)
                    .padding(.horizontal, 10)
                    .padding(.vertical, 6)
                    .focused($editorFocused)
            }
            .frame(maxHeight: .infinity)
            .background(Color(.tertiarySystemBackground))
            .clipShape(.rect(cornerRadius: 10))
        }
        .padding(16)
        .frame(maxHeight: .infinity)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 16))
    }

    private var footerHint: some View {
        HStack(spacing: 6) {
            Image(systemName: "arrow.triangle.2.circlepath")
                .font(.caption2)
            Text("Auto-saves · Linked to this sermon · Synced with the Media tab")
                .font(.caption2)
        }
        .foregroundStyle(.secondary)
        .frame(maxWidth: .infinity, alignment: .center)
    }

    // MARK: - Load & save

    private func loadIfNeeded() {
        guard !hasLoaded else { return }
        hasLoaded = true
        if let current = store.contextNote {
            loadedNoteId = current.id
            noteText = current.personalNotes
        }
    }

    /// Handles the store's context note changing while the sheet is open:
    /// either the remote template for this sermon just synced (our local
    /// note was merged into it — keep the typed text), or the context
    /// resolved for the first time (prefill).
    private func adoptContextNote(_ newId: String?) {
        guard let newId, newId != loadedNoteId,
              var incoming = store.notes.first(where: { $0.id == newId }) else { return }

        let oldNote = loadedNoteId.flatMap { id in store.notes.first(where: { $0.id == id }) }

        if var old = oldNote {
            // Context switched to a different sermon note — flush pending
            // text into the old note, then load the new sermon's notes.
            if old.personalNotes != noteText {
                old.personalNotes = noteText
                store.upsert(old)
            }
            noteText = incoming.personalNotes
        } else if loadedNoteId != nil {
            // Our loaded local note was merged into the published template
            // for the same video — keep whatever the user typed.
            if !noteText.isEmpty && incoming.personalNotes != noteText {
                incoming.personalNotes = noteText
                store.upsert(incoming)
            } else {
                noteText = incoming.personalNotes
            }
        } else {
            // Nothing loaded yet — prefill, or push typed text into it.
            if noteText.isEmpty {
                noteText = incoming.personalNotes
            } else if incoming.personalNotes != noteText {
                incoming.personalNotes = noteText
                store.upsert(incoming)
            }
        }
        loadedNoteId = newId
    }

    private func scheduleSave() {
        guard hasLoaded else { return }
        saveTask?.cancel()
        saveTask = Task { @MainActor in
            try? await Task.sleep(for: .milliseconds(400))
            guard !Task.isCancelled else { return }
            saveNow()
            withAnimation(.easeOut(duration: 0.2)) { savedFlash = true }
            try? await Task.sleep(for: .seconds(1.4))
            guard !Task.isCancelled else { return }
            withAnimation(.easeIn(duration: 0.3)) { savedFlash = false }
        }
    }

    private func saveNow() {
        guard hasLoaded else { return }
        if let id = loadedNoteId, var note = store.notes.first(where: { $0.id == id }) {
            guard note.personalNotes != noteText else { return }
            note.personalNotes = noteText
            store.upsert(note)
        } else {
            let trimmed = noteText.trimmingCharacters(in: .whitespacesAndNewlines)
            guard !trimmed.isEmpty else { return }
            if var current = store.contextNote {
                // A linked note appeared since the sheet opened — write into
                // it instead of creating a second, disconnected note.
                current.personalNotes = noteText
                store.upsert(current)
                loadedNoteId = current.id
            } else {
                // No note exists for this sermon yet — create one linked to
                // the active/live/most-recent video so it stays per-sermon.
                let note = store.createContextNote(personalNotes: noteText)
                loadedNoteId = note.id
            }
        }
    }
}

import SwiftUI

struct SermonNoteEditorView: View {
    @Binding var note: SermonNote
    let onDelete: () -> Void

    @Environment(\.dismiss) private var dismiss
    @State private var showShareSheet = false
    @State private var showDeleteConfirm = false
    @State private var savedFlash = false
    @State private var saveTask: Task<Void, Never>?

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                headerCard
                scriptureCard
                fillInBlanksCard
                if note.blanks.isEmpty && !note.isRemoteTemplate {
                    addBlanksPromptCard
                }
                longFieldCard(
                    title: "Key Points",
                    icon: "list.bullet",
                    color: Theme.pineLight,
                    text: $note.keyPoints,
                    placeholder: "Main ideas from today's message..."
                )
                longFieldCard(
                    title: "Personal Notes",
                    icon: "pencil.and.scribble",
                    color: Theme.earthBrown,
                    text: $note.personalNotes,
                    placeholder: "What is God saying to you?"
                )
                longFieldCard(
                    title: "Prayer Response",
                    icon: "hands.sparkles.fill",
                    color: Theme.gold,
                    text: $note.prayerResponse,
                    placeholder: "How will you respond in prayer?"
                )
            }
            .padding(.horizontal, 20)
            .padding(.vertical, 16)
        }
        .background(Color(.systemGroupedBackground))
        .navigationTitle(note.title.isEmpty ? "Notes" : note.title)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                Menu {
                    Button { showShareSheet = true } label: {
                        Label("Share Notes", systemImage: "square.and.arrow.up")
                    }
                    Button(role: .destructive) {
                        showDeleteConfirm = true
                    } label: {
                        Label("Delete", systemImage: "trash")
                    }
                } label: {
                    Image(systemName: "ellipsis.circle")
                }
            }
            ToolbarItem(placement: .topBarTrailing) {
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
        }
        .onChange(of: note) { _, _ in scheduleSave() }
        .sheet(isPresented: $showShareSheet) {
            ShareSheet(items: [note.shareText])
        }
        .confirmationDialog("Delete these notes?", isPresented: $showDeleteConfirm, titleVisibility: .visible) {
            Button("Delete", role: .destructive) {
                onDelete()
                dismiss()
            }
            Button("Cancel", role: .cancel) {}
        }
    }

    private func scheduleSave() {
        saveTask?.cancel()
        saveTask = Task { @MainActor in
            try? await Task.sleep(for: .milliseconds(350))
            guard !Task.isCancelled else { return }
            withAnimation(.easeOut(duration: 0.2)) { savedFlash = true }
            try? await Task.sleep(for: .seconds(1.4))
            guard !Task.isCancelled else { return }
            withAnimation(.easeIn(duration: 0.3)) { savedFlash = false }
        }
    }

    private var addBlanksPromptCard: some View {
        Button {
            note.blanks.append(FillInBlank())
        } label: {
            HStack(spacing: 10) {
                Image(systemName: "plus.circle.fill")
                    .foregroundStyle(Theme.gold)
                Text("Add Fill-in-the-Blank")
                    .font(.subheadline.weight(.semibold))
                    .foregroundStyle(.primary)
                Spacer()
            }
            .padding(16)
            .background(Color(.secondarySystemBackground))
            .clipShape(.rect(cornerRadius: 16))
        }
        .buttonStyle(.plain)
    }

    private var headerCard: some View {
        VStack(alignment: .leading, spacing: 14) {
            labeledField(label: "Sermon Title") {
                if note.isRemoteTemplate {
                    Text(note.title.isEmpty ? "Untitled Sermon" : note.title)
                        .font(.title3.weight(.semibold))
                        .frame(maxWidth: .infinity, alignment: .leading)
                } else {
                    TextField("Untitled Sermon", text: $note.title)
                        .font(.title3.weight(.semibold))
                }
            }
            Divider()
            labeledField(label: "Speaker") {
                if note.isRemoteTemplate {
                    Text(note.speaker.isEmpty ? "—" : note.speaker)
                        .font(.subheadline)
                        .frame(maxWidth: .infinity, alignment: .leading)
                } else {
                    TextField("Speaker name", text: $note.speaker)
                        .font(.subheadline)
                }
            }
            Divider()
            HStack {
                Text("Date")
                    .font(.caption.weight(.semibold))
                    .foregroundStyle(.secondary)
                Spacer()
                if note.isRemoteTemplate {
                    Text(note.date.formatted(date: .abbreviated, time: .omitted))
                        .font(.subheadline)
                } else {
                    DatePicker("", selection: $note.date, displayedComponents: .date)
                        .labelsHidden()
                }
            }
            if note.isRemoteTemplate {
                HStack(spacing: 6) {
                    Image(systemName: "checkmark.seal.fill")
                        .font(.caption2)
                        .foregroundStyle(Theme.pineLight)
                    Text("Synced from Pine Valley")
                        .font(.caption2.weight(.medium))
                        .foregroundStyle(.secondary)
                }
            }
        }
        .padding(18)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 16))
    }

    private var scriptureCard: some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 8) {
                Image(systemName: "book.fill")
                    .foregroundStyle(Theme.pineLight)
                Text(note.scriptures.count > 1 ? "Scriptures" : "Scripture")
                    .font(.subheadline.weight(.semibold))
                Spacer()
                if note.isRemoteTemplate && note.scriptures.count > 1 {
                    Text("\(note.scriptures.count)")
                        .font(.caption2.weight(.semibold))
                        .foregroundStyle(.secondary)
                        .padding(.horizontal, 8)
                        .padding(.vertical, 2)
                        .background(Color(.tertiarySystemBackground))
                        .clipShape(.capsule)
                }
            }
            if note.isRemoteTemplate {
                if note.scriptures.isEmpty {
                    Text("—")
                        .font(.body)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 10)
                        .background(Color(.tertiarySystemBackground))
                        .clipShape(.rect(cornerRadius: 10))
                } else {
                    VStack(alignment: .leading, spacing: 8) {
                        ForEach(note.scriptures) { passage in
                            scripturePassageRow(passage)
                        }
                    }
                }
            } else {
                TextField("e.g. John 3:16", text: localScriptureBinding)
                    .font(.body)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 10)
                    .background(Color(.tertiarySystemBackground))
                    .clipShape(.rect(cornerRadius: 10))
            }
        }
        .padding(18)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 16))
    }

    private func scripturePassageRow(_ passage: ScripturePassage) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack(spacing: 8) {
                Text(passage.reference.isEmpty ? "Scripture" : passage.reference)
                    .font(.subheadline.weight(.semibold))
                if !passage.translation.isEmpty {
                    Text(passage.translation)
                        .font(.caption2.weight(.semibold))
                        .foregroundStyle(Theme.pineLight)
                        .padding(.horizontal, 6)
                        .padding(.vertical, 2)
                        .background(Theme.pineLight.opacity(0.12))
                        .clipShape(.capsule)
                }
                Spacer(minLength: 0)
            }
            if !passage.text.isEmpty {
                Text(passage.text)
                    .font(.footnote)
                    .foregroundStyle(.secondary)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, 12)
        .padding(.vertical, 10)
        .background(Color(.tertiarySystemBackground))
        .clipShape(.rect(cornerRadius: 10))
    }

    /// Local (user-created) notes keep a simple single-reference field,
    /// stored as the first scripture passage.
    private var localScriptureBinding: Binding<String> {
        Binding(
            get: { note.scriptures.first?.reference ?? "" },
            set: { newValue in
                if note.scriptures.isEmpty {
                    note.scriptures = [ScripturePassage(reference: newValue)]
                } else {
                    note.scriptures[0].reference = newValue
                }
            }
        )
    }

    @ViewBuilder
    private var fillInBlanksCard: some View {
        if !note.blanks.isEmpty {
            VStack(alignment: .leading, spacing: 14) {
                HStack(spacing: 8) {
                    Image(systemName: "text.insert")
                        .foregroundStyle(Theme.gold)
                    Text("Fill in the Blanks")
                        .font(.subheadline.weight(.semibold))
                    Spacer()
                    if note.isRemoteTemplate {
                        Text("\(note.blanks.count)")
                            .font(.caption2.weight(.semibold))
                            .foregroundStyle(.secondary)
                            .padding(.horizontal, 8)
                            .padding(.vertical, 2)
                            .background(Color(.tertiarySystemBackground))
                            .clipShape(.capsule)
                    }
                }
                ForEach(Array(note.blanks.enumerated()), id: \.element.id) { idx, blank in
                    if idx > 0 { Divider() }
                    fillInBlankRow(
                        number: idx + 1,
                        prompt: binding(forPromptAt: idx),
                        answer: binding(forAnswerAt: idx),
                        verseRef: blank.verseRef,
                        readOnlyPrompt: note.isRemoteTemplate
                    )
                }
                if !note.isRemoteTemplate {
                    Button {
                        note.blanks.append(FillInBlank())
                    } label: {
                        Label("Add Blank", systemImage: "plus.circle.fill")
                            .font(.footnote.weight(.semibold))
                    }
                    .buttonStyle(.borderless)
                    .tint(Theme.gold)
                }
            }
            .padding(18)
            .background(Color(.secondarySystemBackground))
            .clipShape(.rect(cornerRadius: 16))
        }
    }

    private func binding(forPromptAt idx: Int) -> Binding<String> {
        Binding(
            get: { note.blanks.indices.contains(idx) ? note.blanks[idx].prompt : "" },
            set: { newValue in
                if note.blanks.indices.contains(idx) {
                    note.blanks[idx].prompt = newValue
                }
            }
        )
    }

    private func binding(forAnswerAt idx: Int) -> Binding<String> {
        Binding(
            get: { note.blanks.indices.contains(idx) ? note.blanks[idx].answer : "" },
            set: { newValue in
                if note.blanks.indices.contains(idx) {
                    note.blanks[idx].answer = newValue
                }
            }
        )
    }

    private func fillInBlankRow(number: Int, prompt: Binding<String>, answer: Binding<String>, verseRef: String, readOnlyPrompt: Bool) -> some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 8) {
                Text("\(number)")
                    .font(.caption.bold())
                    .foregroundStyle(.white)
                    .frame(width: 20, height: 20)
                    .background(Theme.gold)
                    .clipShape(.circle)
                if readOnlyPrompt {
                    FillablePromptView(
                        prompt: prompt.wrappedValue,
                        answer: answer,
                        font: .subheadline
                    )
                    .padding(.top, 2)
                } else {
                    TextField("Prompt (optional)", text: prompt)
                        .font(.footnote)
                        .foregroundStyle(.secondary)
                }
            }
            if !verseRef.isEmpty {
                HStack(spacing: 4) {
                    Image(systemName: "book")
                        .font(.caption2)
                    Text(verseRef)
                        .font(.caption2.weight(.medium))
                }
                .foregroundStyle(Theme.pineLight)
                .padding(.leading, 28)
            }
            if !readOnlyPrompt {
                TextField("Your answer", text: answer)
                    .font(.body)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 10)
                    .background(Color(.tertiarySystemBackground))
                    .clipShape(.rect(cornerRadius: 10))
            }
        }
    }

    private func longFieldCard(title: String, icon: String, color: Color, text: Binding<String>, placeholder: String) -> some View {
        VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 8) {
                Image(systemName: icon)
                    .foregroundStyle(color)
                Text(title)
                    .font(.subheadline.weight(.semibold))
            }
            ZStack(alignment: .topLeading) {
                if text.wrappedValue.isEmpty {
                    Text(placeholder)
                        .font(.body)
                        .foregroundStyle(.tertiary)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 12)
                }
                TextEditor(text: text)
                    .font(.body)
                    .scrollContentBackground(.hidden)
                    .padding(.horizontal, 10)
                    .padding(.vertical, 6)
                    .frame(minHeight: 120)
            }
            .background(Color(.tertiarySystemBackground))
            .clipShape(.rect(cornerRadius: 10))
        }
        .padding(18)
        .background(Color(.secondarySystemBackground))
        .clipShape(.rect(cornerRadius: 16))
    }

    private func labeledField<Content: View>(label: String, @ViewBuilder content: () -> Content) -> some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(label.uppercased())
                .font(.caption2.weight(.semibold))
                .foregroundStyle(.secondary)
                .tracking(0.5)
            content()
        }
    }
}

struct ShareSheet: UIViewControllerRepresentable {
    let items: [Any]

    func makeUIViewController(context: Context) -> UIActivityViewController {
        UIActivityViewController(activityItems: items, applicationActivities: nil)
    }

    func updateUIViewController(_ uiViewController: UIActivityViewController, context: Context) {}
}

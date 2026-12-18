import SwiftUI

struct BibleView: View {
    @State private var viewModel = BibleViewModel()
    @State private var showBookPicker: Bool = false
    @State private var showTranslationPicker: Bool = false
    @State private var showSearch: Bool = false
    @State private var showNotesPanel: Bool = false
    @State private var scrollPosition: Int?

    var body: some View {
        NavigationStack {
            Group {
                if viewModel.chapter == nil && viewModel.isLoading {
                    loadingState
                } else if let error = viewModel.errorMessage, viewModel.chapter == nil {
                    BibleErrorView(message: error) {
                        Task { await viewModel.retry() }
                    }
                } else if viewModel.chapter != nil {
                    readerContent
                } else {
                    loadingState
                }
            }
            .background(Color(.systemBackground))
            .navigationTitle("Bible")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    Button {
                        showSearch = true
                    } label: {
                        Image(systemName: "magnifyingglass")
                            .foregroundStyle(Theme.pineLight)
                    }
                    .disabled(viewModel.selectedBible == nil)
                }
            }
        }
        .task { await viewModel.loadInitial() }
        .sheet(isPresented: $showBookPicker) {
            BibleBookPickerSheet(
                books: viewModel.books,
                currentChapterId: viewModel.chapter?.id
            ) { chapterId in
                showBookPicker = false
                Task { await viewModel.openChapter(id: chapterId) }
            }
        }
        .sheet(isPresented: $showTranslationPicker) {
            BibleTranslationSheet(
                bibles: viewModel.bibles,
                selectedId: viewModel.selectedBible?.id
            ) { bible in
                showTranslationPicker = false
                Task { await viewModel.selectBible(bible) }
            }
        }
        .sheet(isPresented: $showSearch) {
            BibleSearchSheet(bible: viewModel.selectedBible) { chapterId, verseNumber in
                showSearch = false
                Task { await viewModel.openChapter(id: chapterId, scrollToVerse: verseNumber) }
            }
        }
        .sheet(isPresented: $showNotesPanel) {
            BibleNotesSheet()
                .presentationDetents([.medium, .large])
                .presentationDragIndicator(.visible)
        }
    }

    // MARK: - Reader

    private var readerContent: some View {
        VStack(spacing: 0) {
            controlBar

            ZStack {
                chapterScrollView

                if viewModel.isLoading {
                    Color(.systemBackground).opacity(0.6)
                    ProgressView()
                }
            }
            .overlay(alignment: .bottomTrailing) {
                notesFloatingButton
            }
        }
        .safeAreaInset(edge: .bottom) {
            chapterNavigationBar
        }
    }

    private var controlBar: some View {
        HStack(spacing: 10) {
            Button {
                showBookPicker = true
            } label: {
                HStack(spacing: 6) {
                    Image(systemName: "book.fill")
                        .font(.caption)
                    Text(viewModel.chapter?.reference ?? "")
                        .font(.subheadline.weight(.semibold))
                        .lineLimit(1)
                    Image(systemName: "chevron.down")
                        .font(.caption2.weight(.bold))
                }
                .foregroundStyle(.primary)
                .padding(.horizontal, 14)
                .padding(.vertical, 9)
                .frame(maxWidth: .infinity)
                .background(Color(.secondarySystemBackground))
                .clipShape(Capsule())
            }
            .buttonStyle(.plain)

            Button {
                showTranslationPicker = true
            } label: {
                HStack(spacing: 6) {
                    Text(viewModel.selectedBible?.displayAbbreviation ?? "—")
                        .font(.subheadline.weight(.bold))
                        .lineLimit(1)
                    Image(systemName: "chevron.down")
                        .font(.caption2.weight(.bold))
                }
                .foregroundStyle(.white)
                .padding(.horizontal, 14)
                .padding(.vertical, 9)
                .background(Theme.pineLight)
                .clipShape(Capsule())
            }
            .buttonStyle(.plain)
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 10)
    }

    private var notesFloatingButton: some View {
        Button {
            showNotesPanel = true
        } label: {
            Image(systemName: "square.and.pencil")
                .font(.title3.weight(.semibold))
                .foregroundStyle(.white)
                .frame(width: 52, height: 52)
                .background(Theme.pineLight)
                .clipShape(Circle())
                .shadow(color: Theme.pine.opacity(0.35), radius: 10, y: 4)
        }
        .buttonStyle(.plain)
        .padding(.trailing, 20)
        .padding(.bottom, 16)
        .accessibilityLabel("Sermon Notes")
    }

    private var chapterScrollView: some View {
        ScrollView {
            LazyVStack(alignment: .leading, spacing: 14) {
                if let chapter = viewModel.chapter {
                    VStack(alignment: .leading, spacing: 4) {
                        Text(chapter.reference)
                            .font(.system(.largeTitle, design: .serif, weight: .bold))
                        if let bible = viewModel.selectedBible {
                            Text(bible.name)
                                .font(.caption)
                                .foregroundStyle(.secondary)
                        }
                    }
                    .padding(.bottom, 8)
                }

                ForEach(viewModel.verses) { line in
                    verseView(line)
                        .id(line.id)
                }

                if let error = viewModel.errorMessage, viewModel.chapter != nil {
                    inlineError(error)
                }

                if let copyright = viewModel.chapter?.copyright, !copyright.isEmpty {
                    Text(copyright)
                        .font(.caption2)
                        .foregroundStyle(.tertiary)
                        .padding(.top, 16)
                }
            }
            .scrollTargetLayout()
            .padding(.horizontal, 20)
            .padding(.top, 12)
            .padding(.bottom, 32)
        }
        .scrollPosition(id: $scrollPosition, anchor: .top)
        .onChange(of: scrollPosition) { _, newValue in
            viewModel.saveScrollVerse(newValue)
        }
        .onChange(of: viewModel.chapter?.id) { _, _ in
            restoreScrollPosition()
        }
        .onAppear {
            restoreScrollPosition()
        }
    }

    private func verseView(_ line: BibleVerseLine) -> some View {
        Group {
            if let number = line.number {
                (Text("\(number)  ")
                    .font(.footnote.weight(.bold))
                    .foregroundStyle(Theme.pineLight)
                + Text(line.text)
                    .font(.system(.body, design: .serif)))
            } else {
                Text(line.text)
                    .font(.system(.callout, design: .serif))
                    .foregroundStyle(.secondary)
            }
        }
        .lineSpacing(7)
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var chapterNavigationBar: some View {
        HStack {
            Button {
                Task { await viewModel.goPrevious() }
            } label: {
                Image(systemName: "chevron.left")
                    .font(.body.weight(.semibold))
                    .foregroundStyle(viewModel.canGoPrevious ? Theme.pineLight : Color(.tertiaryLabel))
                    .frame(width: 44, height: 44)
                    .background(Color(.secondarySystemBackground))
                    .clipShape(Circle())
            }
            .buttonStyle(.plain)
            .disabled(!viewModel.canGoPrevious || viewModel.isLoading)

            Spacer()

            Text(viewModel.chapter?.reference ?? "")
                .font(.footnote.weight(.semibold))
                .foregroundStyle(.secondary)

            Spacer()

            Button {
                Task { await viewModel.goNext() }
            } label: {
                Image(systemName: "chevron.right")
                    .font(.body.weight(.semibold))
                    .foregroundStyle(viewModel.canGoNext ? Theme.pineLight : Color(.tertiaryLabel))
                    .frame(width: 44, height: 44)
                    .background(Color(.secondarySystemBackground))
                    .clipShape(Circle())
            }
            .buttonStyle(.plain)
            .disabled(!viewModel.canGoNext || viewModel.isLoading)
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 8)
        .background(.bar)
    }

    // MARK: - States

    private var loadingState: some View {
        VStack(spacing: 12) {
            ProgressView()
            Text("Loading Scripture…")
                .font(.subheadline)
                .foregroundStyle(.secondary)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }

    private func inlineError(_ message: String) -> some View {
        VStack(spacing: 10) {
            Text(message)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
            Button("Try Again") {
                Task { await viewModel.retry() }
            }
            .font(.subheadline.weight(.semibold))
            .foregroundStyle(Theme.pineLight)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 20)
    }

    private func restoreScrollPosition() {
        guard let target = viewModel.pendingScrollVerse,
              viewModel.verses.contains(where: { $0.id == target }) else {
            if !viewModel.verses.isEmpty && viewModel.pendingScrollVerse == nil {
                scrollPosition = nil
            }
            viewModel.pendingScrollVerse = nil
            return
        }
        viewModel.pendingScrollVerse = nil
        Task {
            try? await Task.sleep(for: .milliseconds(150))
            withAnimation(.snappy) {
                scrollPosition = target
            }
        }
    }
}

struct BibleErrorView: View {
    let message: String
    let onRetry: () -> Void

    var body: some View {
        VStack(spacing: 14) {
            Image(systemName: "wifi.exclamationmark")
                .font(.system(size: 36))
                .foregroundStyle(.tertiary)

            Text("Couldn't Load Scripture")
                .font(.headline)

            Text(message)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 32)

            Button(action: onRetry) {
                Text("Try Again")
                    .font(.headline)
                    .foregroundStyle(.white)
                    .padding(.horizontal, 28)
                    .padding(.vertical, 12)
                    .background(Theme.pineLight)
                    .clipShape(Capsule())
            }
            .buttonStyle(.plain)
            .padding(.top, 6)
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
    }
}

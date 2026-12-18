import SwiftUI

/// Full-screen "I'm New" dialog. Shows CMS-backed welcome content and can flip
/// in-place to an embedded Planning Center connection card, without leaving the
/// sheet. Present it with `.imNewInfoDialog(isPresented:)`.
struct ImNewInfoDialog: View {
    @Binding var isPresented: Bool

    @State private var showForm: Bool = false
    @State private var content: ResolvedImNewContent = .fallback

    private static let connectionFormURL = URL(string: "https://pinevalleychurch.churchcenter.com/people/forms/1131759")!

    var body: some View {
        ZStack {
            Color(.systemBackground).ignoresSafeArea()

            if showForm {
                formView
                    .transition(.move(edge: .trailing).combined(with: .opacity))
            } else {
                infoView
                    .transition(.move(edge: .leading).combined(with: .opacity))
            }
        }
        .task {
            content = await PageContentService.shared.imNewContent()
        }
        .onDisappear { showForm = false }
    }

    // MARK: - Info view

    private var infoView: some View {
        ScrollView {
            VStack(spacing: 0) {
                hero
                schedule
                blocks
                connectionCardButton
            }
            .padding(.bottom, 36)
        }
        .ignoresSafeArea(edges: .top)
        .overlay(alignment: .topTrailing) {
            Button {
                isPresented = false
            } label: {
                Image(systemName: "xmark")
                    .font(.footnote.weight(.bold))
                    .foregroundStyle(.white)
                    .frame(width: 32, height: 32)
                    .background(.white.opacity(0.18), in: Circle())
            }
            .padding(.trailing, 16)
            .padding(.top, 8)
            .accessibilityLabel("Close")
        }
    }

    private var hero: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("New Here?")
                .font(.caption2.weight(.bold))
                .tracking(1.6)
                .foregroundStyle(Theme.gold)

            (
                Text(content.headingLead + " ")
                    .font(.system(.largeTitle, design: .serif, weight: .bold))
                    .foregroundColor(.white)
                + Text(content.headingAccent)
                    .font(.system(.largeTitle, design: .serif, weight: .bold))
                    .italic()
                    .foregroundColor(Theme.gold)
            )
            .lineSpacing(2)

            Text(content.subheading)
                .font(.subheadline)
                .foregroundStyle(.white.opacity(0.82))
                .lineSpacing(3)
                .fixedSize(horizontal: false, vertical: true)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, 24)
        .padding(.top, 76)
        .padding(.bottom, 32)
        .background {
            LinearGradient(
                colors: [Theme.pine, Theme.deepTeal],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
            .overlay(alignment: .topTrailing) {
                Circle()
                    .fill(Theme.gold.opacity(0.10))
                    .frame(width: 220, height: 220)
                    .offset(x: 80, y: -110)
            }
            .clipped()
        }
    }

    private var schedule: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(alignment: .top, spacing: 14) {
                Image(systemName: "clock.fill")
                    .font(.body)
                    .foregroundStyle(Theme.pineLight)
                    .frame(width: 40, height: 40)
                    .background(Theme.pineLight.opacity(0.12), in: RoundedRectangle(cornerRadius: 10, style: .continuous))

                VStack(alignment: .leading, spacing: 3) {
                    ForEach(Array(scheduleLines.enumerated()), id: \.offset) { index, line in
                        Text(line)
                            .font(index == 0 ? .subheadline.weight(.semibold) : .subheadline)
                            .foregroundStyle(index == 1 ? Theme.pineLight : (index == 0 ? .primary : .secondary))
                            .fontWeight(index == 1 ? .semibold : nil)
                    }
                }
                Spacer(minLength: 0)
            }

            HStack(alignment: .top, spacing: 8) {
                Image(systemName: "dot.radiowaves.left.and.right")
                    .font(.caption)
                    .foregroundStyle(Theme.gold)
                Text("The second service is streamed live, and services last about 1 hour 15 minutes.")
                    .font(.caption)
                    .foregroundStyle(.secondary)
                    .lineSpacing(2)
                    .fixedSize(horizontal: false, vertical: true)
            }
            .padding(10)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(Theme.gold.opacity(0.09), in: RoundedRectangle(cornerRadius: 10, style: .continuous))
        }
        .padding(16)
        .background(Color(.secondarySystemBackground), in: RoundedRectangle(cornerRadius: 16, style: .continuous))
        .padding(.horizontal, 20)
        .padding(.top, 20)
    }

    private var scheduleLines: [String] {
        content.scheduleBody
            .components(separatedBy: .newlines)
            .map { $0.trimmingCharacters(in: .whitespaces) }
            .filter { !$0.isEmpty }
    }

    private var blocks: some View {
        VStack(spacing: 12) {
            ForEach(Array(content.blocks.prefix(3).enumerated()), id: \.offset) { _, block in
                infoBlockCard(block)
            }
        }
        .padding(.horizontal, 20)
        .padding(.top, 14)
    }

    private func infoBlockCard(_ block: InfoBlock) -> some View {
        let title = block.title ?? ""
        return VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 12) {
                Image(systemName: Self.icon(for: title))
                    .font(.body)
                    .foregroundStyle(Theme.pineLight)
                    .frame(width: 38, height: 38)
                    .background(Theme.pineLight.opacity(0.12), in: RoundedRectangle(cornerRadius: 10, style: .continuous))

                VStack(alignment: .leading, spacing: 2) {
                    if let eyebrow = block.eyebrow, !eyebrow.isEmpty {
                        Text(eyebrow.uppercased())
                            .font(.system(size: 10, weight: .bold))
                            .tracking(1.1)
                            .foregroundStyle(Theme.gold)
                    }
                    Text(title)
                        .font(.system(.headline, design: .serif, weight: .bold))
                }
                Spacer(minLength: 0)
            }

            Text(InlineHTML.attributed(block.body ?? ""))
                .foregroundStyle(.secondary)
                .lineSpacing(3)
                .fixedSize(horizontal: false, vertical: true)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color(.secondarySystemBackground), in: RoundedRectangle(cornerRadius: 16, style: .continuous))
    }

    /// Maps a CMS block title to its icon, with a neutral fallback for new blocks.
    private static func icon(for title: String) -> String {
        switch title.trimmingCharacters(in: .whitespaces).lowercased() {
        case "what to expect": return "person.2.fill"
        case "kids during service": return "figure.and.child.holdinghands"
        case "everyone is welcome": return "heart.fill"
        default: return "sparkles"
        }
    }

    private var connectionCardButton: some View {
        Button {
            withAnimation(.snappy(duration: 0.28)) { showForm = true }
        } label: {
            HStack(spacing: 10) {
                Text("Fill out a connection card")
                    .font(.headline)
                Image(systemName: "arrow.right")
                    .font(.subheadline.weight(.semibold))
            }
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 16)
            .background(Theme.pineLight, in: RoundedRectangle(cornerRadius: 14, style: .continuous))
        }
        .buttonStyle(.plain)
        .sensoryFeedback(.impact(flexibility: .soft), trigger: showForm)
        .padding(.horizontal, 20)
        .padding(.top, 18)
    }

    // MARK: - Form view

    private var formView: some View {
        VStack(spacing: 0) {
            HStack(spacing: 12) {
                Button {
                    withAnimation(.snappy(duration: 0.28)) { showForm = false }
                } label: {
                    Image(systemName: "chevron.left")
                        .font(.body.weight(.semibold))
                        .foregroundStyle(Theme.pineLight)
                        .frame(width: 32, height: 32)
                }
                .accessibilityLabel("Back")

                Text("Connection Card")
                    .font(.headline)

                Spacer()

                Button {
                    isPresented = false
                } label: {
                    Image(systemName: "xmark")
                        .font(.footnote.weight(.bold))
                        .foregroundStyle(.secondary)
                        .frame(width: 32, height: 32)
                }
                .accessibilityLabel("Close")
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 10)
            .background(.bar)
            .overlay(alignment: .bottom) {
                Divider()
            }

            InAppWebView(url: Self.connectionFormURL)
                .ignoresSafeArea(edges: .bottom)
        }
    }
}

private struct ImNewInfoDialogModifier: ViewModifier {
    @Binding var isPresented: Bool

    func body(content: Content) -> some View {
        content.sheet(isPresented: $isPresented) {
            ImNewInfoDialog(isPresented: $isPresented)
        }
    }
}

extension View {
    /// Presents the "I'm New" info dialog (welcome content + embedded connection card).
    func imNewInfoDialog(isPresented: Binding<Bool>) -> some View {
        modifier(ImNewInfoDialogModifier(isPresented: isPresented))
    }
}

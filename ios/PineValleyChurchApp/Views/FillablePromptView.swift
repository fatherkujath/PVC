import SwiftUI

/// A fill-in-the-blank prompt rendered inline: text segments flow around
/// tappable blank slots. Underscore runs in the prompt (`______`) become
/// blanks; when the prompt has none, an editable blank is appended at the end.
/// The first slot is the editable answer field; any extra slots render as
/// styled static underlines (one saved answer per blank item).
struct FillablePromptView: View {
    let prompt: String
    @Binding var answer: String
    var isRevealed: Bool = false
    var publishedAnswers: [String] = []
    var font: Font = .body

    private struct PromptSegment: Identifiable {
        enum Kind { case text(String), editableBlank, staticBlank }
        let id: Int
        let kind: Kind
    }

    private var segments: [PromptSegment] {
        var result: [PromptSegment] = []
        var id = 0
        var slotIndex = 0
        var searchStart = prompt.startIndex

        while let range = prompt[searchStart...].firstRange(of: Self.blankPattern) {
            let text = String(prompt[searchStart..<range.lowerBound])
            if !text.isEmpty { result.append(PromptSegment(id: id, kind: .text(text))); id += 1 }
            result.append(PromptSegment(id: id, kind: slotIndex == 0 ? .editableBlank : .staticBlank))
            id += 1
            slotIndex += 1
            searchStart = range.upperBound
        }

        let tail = String(prompt[searchStart...])
        if !tail.isEmpty {
            result.append(PromptSegment(id: id, kind: .text(tail))); id += 1
        }
        if slotIndex == 0 {
            result.append(PromptSegment(id: id, kind: .editableBlank)); id += 1
        }
        return result
    }

    private static let blankPattern = /_{2,}/

    /// True when the revealed published answers contain the user's answer
    /// (trimmed, case-insensitive) — used to tint the underline green.
    private var isMatched: Bool {
        guard isRevealed, !publishedAnswers.isEmpty else { return false }
        let normalized = Self.normalize(answer)
        return !normalized.isEmpty && publishedAnswers.contains { Self.normalize($0) == normalized }
    }

    private static func normalize(_ value: String) -> String {
        value.trimmingCharacters(in: .whitespacesAndNewlines)
            .components(separatedBy: .whitespacesAndNewlines)
            .joined(separator: " ")
            .lowercased()
    }

    var body: some View {
        HStack(alignment: .firstTextBaseline, spacing: 4) {
            ForEach(segments) { segment in
                switch segment.kind {
                case .text(let text):
                    Text(text)
                        .font(font)
                        .foregroundStyle(.primary)
                        .lineSpacing(5)
                        .fixedSize(horizontal: false, vertical: true)
                case .editableBlank:
                    blankField
                case .staticBlank:
                    staticBlank
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var underlineColor: Color {
        isMatched ? Theme.pineLight : Theme.gold
    }

    private var blankField: some View {
        TextField("Answer", text: $answer)
            .font(font)
            .fontWeight(.semibold)
            .foregroundStyle(Theme.navyText)
            .multilineTextAlignment(.center)
            .tint(Theme.gold)
            .frame(minWidth: 76, maxWidth: 170)
            .padding(.vertical, 2)
            .background(alignment: .bottom) {
                Rectangle()
                    .fill(underlineColor)
                    .frame(height: 1.5)
                    .offset(y: 3)
            }
            .accessibilityLabel("Fill in the blank")
    }

    private var staticBlank: some View {
        Rectangle()
            .fill(underlineColor.opacity(0.7))
            .frame(width: 56, height: 1.5)
            .padding(.vertical, 8)
    }
}

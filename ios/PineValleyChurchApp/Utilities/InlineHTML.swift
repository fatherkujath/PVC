import SwiftUI

/// Renders the small subset of inline HTML the CMS produces (`<strong>`, `<b>`,
/// `<em>`, `<i>`, `<br>`, `<p>`) as an `AttributedString`. Unknown tags are
/// dropped rather than shown as literal text.
enum InlineHTML {
    static func attributed(_ html: String, font: Font = .subheadline) -> AttributedString {
        var result = AttributedString()
        var buffer = ""
        var boldDepth = 0
        var italicDepth = 0
        var index = html.startIndex

        func flush() {
            guard !buffer.isEmpty else { return }
            var run = AttributedString(decodeEntities(buffer))
            run.font = styledFont(base: font, bold: boldDepth > 0, italic: italicDepth > 0)
            result.append(run)
            buffer = ""
        }

        while index < html.endIndex {
            let character = html[index]
            guard character == "<", let closing = html[index...].firstIndex(of: ">") else {
                buffer.append(character)
                index = html.index(after: index)
                continue
            }

            let rawTag = html[html.index(after: index)..<closing]
                .trimmingCharacters(in: .whitespaces)
                .lowercased()
            let tag = rawTag.hasSuffix("/") ? String(rawTag.dropLast()).trimmingCharacters(in: .whitespaces) : rawTag
            let name = tag.split(separator: " ").first.map(String.init) ?? tag

            flush()

            switch name {
            case "strong", "b": boldDepth += 1
            case "/strong", "/b": boldDepth = max(0, boldDepth - 1)
            case "em", "i": italicDepth += 1
            case "/em", "/i": italicDepth = max(0, italicDepth - 1)
            case "br": buffer.append("\n")
            case "/p": buffer.append("\n\n")
            default: break
            }

            index = html.index(after: closing)
        }

        flush()

        while let last = result.characters.last, last == "\n" || last == " " {
            result.removeSubrange(result.index(beforeCharacter: result.endIndex)..<result.endIndex)
        }
        return result
    }

    private static func styledFont(base: Font, bold: Bool, italic: Bool) -> Font {
        var font = base
        if bold { font = font.weight(.semibold) }
        if italic { font = font.italic() }
        return font
    }

    private static func decodeEntities(_ text: String) -> String {
        var output = text
        let entities: [(String, String)] = [
            ("&nbsp;", "\u{00A0}"),
            ("&rsquo;", "'"),
            ("&lsquo;", "'"),
            ("&ldquo;", "\u{201C}"),
            ("&rdquo;", "\u{201D}"),
            ("&mdash;", "—"),
            ("&ndash;", "–"),
            ("&hellip;", "…"),
            ("&#39;", "'"),
            ("&quot;", "\""),
            ("&lt;", "<"),
            ("&gt;", ">"),
            ("&amp;", "&")
        ]
        for (entity, replacement) in entities {
            output = output.replacingOccurrences(of: entity, with: replacement)
        }
        return output
    }
}

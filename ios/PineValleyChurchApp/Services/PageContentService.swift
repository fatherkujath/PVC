import Foundation

/// Loads CMS page content by slug (e.g. `connect/im-new`) from the `page_content`
/// table. Results are cached for the app session; any failure falls back to the
/// bundled copy so the UI always has something to show.
@MainActor
final class PageContentService {
    static let shared = PageContentService()

    static let imNewKey = "connect/im-new"

    private var cache: [String: ResolvedImNewContent] = [:]

    private init() {}

    func imNewContent() async -> ResolvedImNewContent {
        if let cached = cache[Self.imNewKey] { return cached }

        do {
            let rows: [PageContentRow] = try await SupabaseService.shared.fetch(
                "page_content",
                query: [
                    "key": "eq.\(Self.imNewKey)",
                    "select": "content",
                    "limit": "1"
                ]
            )
            let resolved = ResolvedImNewContent.resolve(rows.first?.content)
            cache[Self.imNewKey] = resolved
            return resolved
        } catch {
            // The CMS table may not be exposed yet — bundled copy keeps the screen usable.
            return .fallback
        }
    }
}

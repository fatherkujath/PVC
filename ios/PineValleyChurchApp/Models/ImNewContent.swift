import Foundation

/// CMS-backed content for the `connect/im-new` page, mirroring the website's
/// section/field schema (`hero`, `schedule`, `info_blocks`).
nonisolated struct ImNewContent: Decodable, Sendable, Equatable {
    struct Hero: Decodable, Sendable, Equatable {
        let headingLead: String?
        let headingAccent: String?
        let subheading: String?
    }

    struct Schedule: Decodable, Sendable, Equatable {
        let body: String?
    }

    struct InfoBlocks: Decodable, Sendable, Equatable {
        let blocks: [InfoBlock]?
    }

    let hero: Hero?
    let schedule: Schedule?
    let infoBlocks: InfoBlocks?
}

/// A single "what to expect" style card. `body` may contain inline HTML
/// (`<strong>`, `<em>`, `<br>`), which is rendered as styled text.
nonisolated struct InfoBlock: Decodable, Sendable, Equatable, Identifiable {
    let eyebrow: String?
    let title: String?
    let body: String?

    var id: String { "\(eyebrow ?? "")|\(title ?? "")" }
}

/// A `page_content` row keyed by slug.
nonisolated struct PageContentRow: Decodable, Sendable {
    let content: ImNewContent?
}

/// Content with every field guaranteed — CMS values merged over bundled defaults.
nonisolated struct ResolvedImNewContent: Sendable, Equatable {
    let headingLead: String
    let headingAccent: String
    let subheading: String
    let scheduleBody: String
    let blocks: [InfoBlock]

    /// Bundled copy shown instantly on open and whenever the CMS is unreachable.
    static let fallback = ResolvedImNewContent(
        headingLead: "We're Glad",
        headingAccent: "You're Here",
        subheading: "Pine Valley Church is a place where people can meet Jesus, engage in life-giving community, and everyone is welcome.",
        scheduleBody: "Sunday Services\n8:30 AM & 10:30 AM\nAdult Sunday School at 9:00 AM",
        blocks: [
            InfoBlock(
                eyebrow: "Sunday Mornings",
                title: "What to Expect",
                body: "Our services start with our live band leading us in worship — the words are on screen and you're free to join in however you're comfortable. Then a few announcements about what's coming up, followed by an <strong>encouraging, Bible-based message</strong> with practical takeaways for your week."
            ),
            InfoBlock(
                eyebrow: "PVC Kids",
                title: "Kids During Service",
                body: "We offer <strong>Kids Church for birth through 5th grade</strong> during both services. Check in on the Northeast side of the building — our team creates a fun, safe environment where kids learn about God's love in age-appropriate ways."
            ),
            InfoBlock(
                eyebrow: "Come As You Are",
                title: "Everyone is Welcome",
                body: "There's no dress code — wear whatever you're comfortable in. Our <strong>coffee shop</strong> is open before and after each service, so come early, grab a drink, and meet a few friendly faces."
            )
        ]
    )

    /// Merges CMS values over the bundled defaults, field by field, so a partial
    /// or partially-empty CMS record never blanks out the screen.
    static func resolve(_ content: ImNewContent?) -> ResolvedImNewContent {
        let defaults = ResolvedImNewContent.fallback
        guard let content else { return defaults }

        let cmsBlocks = (content.infoBlocks?.blocks ?? []).filter { block in
            !(block.title ?? "").trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
        }

        return ResolvedImNewContent(
            headingLead: nonEmpty(content.hero?.headingLead) ?? defaults.headingLead,
            headingAccent: nonEmpty(content.hero?.headingAccent) ?? defaults.headingAccent,
            subheading: nonEmpty(content.hero?.subheading) ?? defaults.subheading,
            scheduleBody: nonEmpty(content.schedule?.body) ?? defaults.scheduleBody,
            blocks: cmsBlocks.isEmpty ? defaults.blocks : cmsBlocks
        )
    }

    private static func nonEmpty(_ value: String?) -> String? {
        guard let trimmed = value?.trimmingCharacters(in: .whitespacesAndNewlines), !trimmed.isEmpty else {
            return nil
        }
        return trimmed
    }
}

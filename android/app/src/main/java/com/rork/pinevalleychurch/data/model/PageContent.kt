package com.rork.pinevalleychurch.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * CMS-backed content for the `connect/im-new` page, mirroring the website's
 * section/field schema (`hero`, `schedule`, `info_blocks`).
 */
@Serializable
data class ImNewHero(
    @SerialName("heading_lead") val headingLead: String? = null,
    @SerialName("heading_accent") val headingAccent: String? = null,
    val subheading: String? = null
)

@Serializable
data class ImNewSchedule(
    val body: String? = null
)

/** A single "what to expect" card. [body] may contain inline HTML such as `<strong>`. */
@Serializable
data class InfoBlock(
    val eyebrow: String = "",
    val title: String = "",
    val body: String = ""
)

@Serializable
data class ImNewInfoBlocks(
    val blocks: List<InfoBlock> = emptyList()
)

@Serializable
data class ImNewContent(
    val hero: ImNewHero? = null,
    val schedule: ImNewSchedule? = null,
    @SerialName("info_blocks") val infoBlocks: ImNewInfoBlocks? = null
)

/** A `page_content` row keyed by slug. */
@Serializable
data class PageContentRow(
    val content: ImNewContent? = null
)

/** Content with every field guaranteed — CMS values merged over bundled defaults. */
data class ResolvedImNewContent(
    val headingLead: String,
    val headingAccent: String,
    val subheading: String,
    val scheduleBody: String,
    val blocks: List<InfoBlock>
) {
    companion object {
        /** Bundled copy shown instantly on open and whenever the CMS is unreachable. */
        val fallback = ResolvedImNewContent(
            headingLead = "We're Glad",
            headingAccent = "You're Here",
            subheading = "Pine Valley Church is a place where people can meet Jesus, engage in life-giving community, and everyone is welcome.",
            scheduleBody = "Sunday Services\n8:30 AM & 10:30 AM\nAdult Sunday School at 9:00 AM",
            blocks = listOf(
                InfoBlock(
                    eyebrow = "Sunday Mornings",
                    title = "What to Expect",
                    body = "Our services start with our live band leading us in worship — the words are on screen and you're free to join in however you're comfortable. Then a few announcements about what's coming up, followed by an <strong>encouraging, Bible-based message</strong> with practical takeaways for your week."
                ),
                InfoBlock(
                    eyebrow = "PVC Kids",
                    title = "Kids During Service",
                    body = "We offer <strong>Kids Church for birth through 5th grade</strong> during both services. Check in on the Northeast side of the building — our team creates a fun, safe environment where kids learn about God's love in age-appropriate ways."
                ),
                InfoBlock(
                    eyebrow = "Come As You Are",
                    title = "Everyone is Welcome",
                    body = "There's no dress code — wear whatever you're comfortable in. Our <strong>coffee shop</strong> is open before and after each service, so come early, grab a drink, and meet a few friendly faces."
                )
            )
        )

        /**
         * Merges CMS values over the bundled defaults, field by field, so a partial
         * or partially-empty CMS record never blanks out the screen.
         */
        fun resolve(content: ImNewContent?): ResolvedImNewContent {
            if (content == null) return fallback
            val cmsBlocks = content.infoBlocks?.blocks.orEmpty().filter { it.title.isNotBlank() }
            return ResolvedImNewContent(
                headingLead = content.hero?.headingLead.orDefault(fallback.headingLead),
                headingAccent = content.hero?.headingAccent.orDefault(fallback.headingAccent),
                subheading = content.hero?.subheading.orDefault(fallback.subheading),
                scheduleBody = content.schedule?.body.orDefault(fallback.scheduleBody),
                blocks = cmsBlocks.ifEmpty { fallback.blocks }
            )
        }

        private fun String?.orDefault(fallbackValue: String): String {
            val trimmed = this?.trim()
            return if (trimmed.isNullOrEmpty()) fallbackValue else trimmed
        }
    }
}

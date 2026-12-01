package org.towerporchfest.model

data class Sponsor(
    val id: String,
    val name: String,
    /** Sponsorship tier as the backend numbers it: 0 is the highest. See [sponsorLevelTitle]. */
    val level: Int,
    /** Empty when the sponsor has no website. */
    val website: String,
    val logoUrl: String?,
    /** The sponsor's porch on the map, if it has one. */
    val porchId: String?,
)

/** Sponsors of one tier, in display order. */
data class SponsorGroup(
    val level: Int,
    val title: String,
    val sponsors: List<Sponsor>,
)

/** Tier headings, matching the website's home page. Levels the app doesn't know get a plain heading. */
// The numbers are the backend's tier ids; naming each would only repeat the string beside it.
@Suppress("MagicNumber")
fun sponsorLevelTitle(level: Int): String = when (level) {
    0 -> "Event Sponsor"
    1 -> "Diamond Sponsors"
    2 -> "Platinum Sponsors"
    3 -> "Gold Sponsors"
    4 -> "Community Sponsors"
    else -> "Sponsors"
}

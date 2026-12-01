package org.towerporchfest.model

/**
 * Headline facts shown on the home tab, copied from the website's home page. The backend has
 * no endpoint for these yet; when it does, they should come from the snapshot instead.
 */
// Plain vals, not consts, so Swift reads them as `FestivalInfo.shared.name` and not `.NAME`.
@Suppress("MayBeConstant")
object FestivalInfo {
    val name: String = "Tower Porchfest"
    val location: String = "Fresno, CA"
    val date: String = "April 24, 2027"
    val tagline: String = "A Free Music and Art Community Festival"
    val website: String = "https://towerporchfest.org"
}

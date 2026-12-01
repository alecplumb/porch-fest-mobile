package org.towerporchfest.ui

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.towerporchfest.model.Amenity
import org.towerporchfest.model.Genre
import org.towerporchfest.model.MapPin
import org.towerporchfest.model.Porch
import org.towerporchfest.model.PorchPerformance
import org.towerporchfest.model.ScheduleItem
import org.towerporchfest.model.Sponsor
import org.towerporchfest.ui.theme.PorchFestTheme

/**
 * The app theme and a surface, which is what a screen sits on. Previews sit beside the stateless
 * `XContent` they show and are annotated `@PreviewLightDark`.
 */
@Composable
fun PreviewSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    PorchFestTheme { Surface(modifier = modifier, content = content) }
}

/** Made-up festival data for previews. Never real data, and never used outside a preview. */
object PreviewData {
    val genres = listOf(Genre(1, "Rock", "rock"), Genre(2, "Folk", "folk"), Genre(3, "Jazz", "jazz"))

    val schedule = listOf(
        ScheduleItem("perf-1", 13 * 60, 13 * 60 + 45, "The Olives", null, "Rock, Folk", "porch-blue", "Blue Porch", 7, "123 Olive Ave"),
        ScheduleItem("perf-2", 13 * 60, 14 * 60, "Solo Sam", null, "", "porch-plain", "", null, "9 Wishon Ave"),
        ScheduleItem("perf-3", 23 * 60 + 30, 24 * 60 + 30, "Night Owls", null, "Jazz", "porch-plain", "", null, "9 Wishon Ave"),
    )

    val porch = Porch(
        id = "porch-blue", slug = "blue-porch", name = "Blue Porch", number = 7,
        details = "Shady front yard with room for chairs. Lemonade stand run by the kids next door.",
        streetAddress = "123 Olive Ave", city = "Fresno", latitude = 36.765, longitude = -119.805, imageUrl = null,
        sponsorName = "Tower Yoga", sponsorLogoUrl = null, amenities = listOf(Amenity.PARKING, Amenity.RESTROOM, Amenity.DRINKING_WATER),
    )

    val performances = listOf(
        PorchPerformance("perf-1", 13 * 60, 13 * 60 + 45, "The Olives", "Two guitars and a kick drum.", "", null, "Rock, Folk"),
        PorchPerformance("perf-4", 14 * 60, 15 * 60, "Valley Strings", "", "", null, ""),
    )

    val sponsors = listOf(
        Sponsor("1", "Valley Radio", 0, "https://example.com", null, null),
        Sponsor("2", "Tower Yoga", 2, "", null, "porch-blue"),
        Sponsor("3", "Alpha Print", 2, "https://example.com", null, null),
        Sponsor("4", "Olive Avenue Hardware", 2, "", null, null),
    )

    val pins = listOf(
        MapPin("porch-blue", "#7 Blue Porch", 7, 36.765, -119.805, 1, true),
        MapPin("porch-plain", "9 Wishon Ave", null, 36.76, -119.8, 2, false),
    )
}

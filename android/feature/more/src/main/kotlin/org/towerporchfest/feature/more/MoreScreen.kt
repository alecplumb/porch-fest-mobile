package org.towerporchfest.feature.more

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.PreviewLightDark
import org.towerporchfest.ui.PreviewSurface
import org.towerporchfest.ui.SectionHeader

private const val CREATOR_COMPANY = "Etherwalker Labs"
private const val CREATOR_NAME = "Alec Plumb"
private const val CREATOR_EMAIL = "alec@etherwalker.com"

/** What the About section shows; the app module fills it in from its build. */
data class AppInfo(val name: String, val versionName: String, val versionCode: Int, val isDebug: Boolean)

/** The More tab: about the app and, in debug builds, the way into Debug Settings. */
@Composable
fun MoreScreen(app: AppInfo, onOpenDebugSettings: () -> Unit, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SectionHeader("About")
        ListItem(
            headlineContent = { Text(app.name) },
            supportingContent = { Text("Version ${app.versionName} (${app.versionCode})") },
        )
        HorizontalDivider()

        SectionHeader("Created by")
        ListItem(headlineContent = { Text(CREATOR_COMPANY) }, supportingContent = { Text(CREATOR_NAME) })
        ListItem(
            headlineContent = { Text(CREATOR_EMAIL, color = MaterialTheme.colorScheme.secondary) },
            supportingContent = { Text("Send an email") },
            modifier = Modifier.clickable { uriHandler.openUri("mailto:$CREATOR_EMAIL") },
        )

        if (app.isDebug) {
            HorizontalDivider()
            SectionHeader("Developer")
            ListItem(
                headlineContent = { Text("Debug Settings") },
                supportingContent = { Text("Environment and other developer options") },
                modifier = Modifier.clickable(onClick = onOpenDebugSettings),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun MorePreview() {
    PreviewSurface { MoreScreen(AppInfo("Porch Fest", "0.1.0", 1, isDebug = true), onOpenDebugSettings = {}) }
}

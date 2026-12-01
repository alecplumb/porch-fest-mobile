package org.towerporchfest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import org.towerporchfest.app.ui.AppNavigation
import org.towerporchfest.ui.LocalViewModelFactory
import org.towerporchfest.ui.theme.PorchFestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Hands over from the system splash screen (Theme.PorchFest.Starting) to the app theme.
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val component = (application as PorchFestApp).component
        setContent {
            // Every screen's view model comes from the graph through this one factory.
            CompositionLocalProvider(LocalViewModelFactory provides component.viewModelFactory) {
                PorchFestTheme { AppNavigation(component.config) }
            }
        }
    }
}

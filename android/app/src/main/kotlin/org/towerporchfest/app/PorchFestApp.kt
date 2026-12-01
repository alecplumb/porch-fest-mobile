package org.towerporchfest.app

import android.app.Application
import org.towerporchfest.model.AppConfig

class PorchFestApp : Application() {
    /** The DI graph, built on first use. Nothing in it starts until something asks for it. */
    val component: AppComponent by lazy {
        // BASE_URL and ENVIRONMENT come from the build type (see app/build.gradle.kts).
        val config = AppConfig(
            baseUrl = BuildConfig.BASE_URL,
            environment = BuildConfig.ENVIRONMENT,
            mapStyleUrl = AppConfig.DEFAULT_MAP_STYLE_URL,
        )
        AppComponent::class.create(this, config)
    }
}

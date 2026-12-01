package org.towerporchfest.app

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import org.towerporchfest.model.AppConfig
import org.towerporchfest.model.UserAgent

class PorchFestApp : Application() {
    /** The DI graph, built on first use. Building it starts nothing. */
    val component: AppComponent by lazy {
        // BASE_URL and ENVIRONMENT come from the build type (see app/build.gradle.kts).
        val config = AppConfig(
            baseUrl = BuildConfig.BASE_URL,
            environment = BuildConfig.ENVIRONMENT,
            mapStyleUrl = AppConfig.DEFAULT_MAP_STYLE_URL,
        )
        AppComponent::class.create(this, config, UserAgent("PorchFest/${BuildConfig.VERSION_NAME} (Android)"))
    }

    override fun onCreate() {
        super.onCreate()
        // Debug lines (every HTTP request, for one) are for debug builds only.
        Logger.setMinSeverity(if (BuildConfig.DEBUG) Severity.Debug else Severity.Info)

        // The one place a sync is asked for without the user asking: at launch and on every
        // return to the foreground. Screens only observe the database.
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) = component.syncEngine.requestSync()
            },
        )
    }
}

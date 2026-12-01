package org.towerporchfest.app

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModelProvider
import me.tatarka.inject.annotations.Provides
import org.towerporchfest.data.SyncEngine
import org.towerporchfest.model.AppConfig
import org.towerporchfest.model.UserAgent
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.MergeComponent
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

/**
 * The Android app's graph: every @ContributesTo(AppScope) interface in the :di modules this
 * module depends on, merged. iOS has its own in shared/ios. What the app asks the graph for is
 * declared here; a binding that is missing fails the build, not a screen.
 */
@MergeComponent(AppScope::class)
@SingleIn(AppScope::class)
abstract class AppComponent(
    @get:Provides val app: Application,
    @get:Provides val config: AppConfig,
    @get:Provides val userAgent: UserAgent,
) {
    abstract val viewModelFactory: ViewModelProvider.Factory
    abstract val syncEngine: SyncEngine

    @Provides fun provideContext(): Context = app
}

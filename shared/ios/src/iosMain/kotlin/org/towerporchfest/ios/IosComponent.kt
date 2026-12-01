package org.towerporchfest.ios

import androidx.lifecycle.ViewModelProvider
import me.tatarka.inject.annotations.Provides
import org.towerporchfest.data.SyncEngine
import org.towerporchfest.model.AppConfig
import org.towerporchfest.model.UserAgent
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.MergeComponent
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

/**
 * The iOS app's graph: every @ContributesTo(AppScope) interface among this module's
 * dependencies, merged. Android has its own in the app module. What the app asks the graph
 * for is declared here; everything else is an implementation detail of the :di modules.
 */
@MergeComponent(AppScope::class)
@SingleIn(AppScope::class)
abstract class IosComponent(
    @get:Provides val config: AppConfig,
    @get:Provides val userAgent: UserAgent,
) {
    abstract val viewModelFactory: ViewModelProvider.Factory
    abstract val syncEngine: SyncEngine
}

// KSP generates the component per target, so shared iOS code reaches it through this.
@MergeComponent.CreateComponent
expect fun createIosComponent(config: AppConfig, userAgent: UserAgent): IosComponent

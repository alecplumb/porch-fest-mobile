package org.towerporchfest.ios

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.MutableCreationExtras
import org.towerporchfest.feature.map.MapViewModel
import org.towerporchfest.feature.porch.HomeViewModel
import org.towerporchfest.feature.porch.PorchDetailViewModel
import org.towerporchfest.feature.schedule.ScheduleViewModel
import org.towerporchfest.model.AppConfig
import org.towerporchfest.model.UserAgent
import kotlin.reflect.KClass

/** Swift-facing entry point to the shared code. The DI library's own API stays out of Swift. */
object SharedApp {
    internal lateinit var component: IosComponent
        private set

    /** Call once from the SwiftUI `App` initialiser, before any view asks for a view model. */
    fun start(config: AppConfig, userAgent: UserAgent) {
        check(!::component.isInitialized) { "SharedApp.start called twice" }
        component = createIosComponent(config, userAgent)
    }

    /** Brings the offline data up to date in the background. Call at launch and on every return to the foreground. */
    fun requestSync() = component.syncEngine.requestSync()
}

/**
 * Owns the shared view models for one SwiftUI screen. Create one per screen-level object and
 * call [clear] when that object is deallocated; this cancels each view model's coroutines,
 * the same way Android does when a screen leaves the back stack.
 */
class ViewModelOwner {
    private val store = ViewModelStore()

    fun homeViewModel(): HomeViewModel = resolve("home", HomeViewModel::class)

    fun scheduleViewModel(): ScheduleViewModel = resolve("schedule", ScheduleViewModel::class)

    fun mapViewModel(): MapViewModel = resolve("map", MapViewModel::class)

    fun porchDetailViewModel(porchId: String): PorchDetailViewModel =
        resolve("porch:$porchId", PorchDetailViewModel::class, MutableCreationExtras().apply { set(PorchDetailViewModel.PorchId, porchId) })

    fun clear() = store.clear()

    // The provider returns the stored view model for a key, or builds it through the graph's factory.
    private fun <T : ViewModel> resolve(key: String, type: KClass<T>, extras: MutableCreationExtras = MutableCreationExtras()): T =
        ViewModelProvider.create(store, SharedApp.component.viewModelFactory, extras)[key, type]
}

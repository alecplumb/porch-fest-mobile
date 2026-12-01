package org.towerporchfest.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import kotlin.reflect.KClass

/**
 * One view model the graph can build. A feature's :di module contributes these into a set, so
 * neither app has to list view models: Android's `injectedViewModel()` and iOS's `ViewModelOwner`
 * both go through the one [ViewModelFactory] made from the set.
 *
 * [create] receives the caller's extras, which is how a view model gets a runtime argument such
 * as a porch id without the graph knowing about it.
 */
class ViewModelEntry(val type: KClass<out ViewModel>, val create: (CreationExtras) -> ViewModel)

/** Builds whichever view model is asked for from the contributed [ViewModelEntry] set. */
class ViewModelFactory(entries: Set<ViewModelEntry>) : ViewModelProvider.Factory {
    private val creators = entries.associate { it.type to it.create }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: KClass<T>, extras: CreationExtras): T {
        val create = creators[modelClass] ?: error("No ViewModelEntry contributed for ${modelClass.simpleName}")
        return create(extras) as T
    }
}

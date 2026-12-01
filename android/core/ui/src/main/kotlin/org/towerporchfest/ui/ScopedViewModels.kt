package org.towerporchfest.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner

/**
 * Gives [content] its own view model scope, cleared when [content] leaves the composition or
 * [key] changes. For something that comes and goes inside one screen, such as a bottom sheet:
 * without this its view models would live in the screen's scope and pile up, one per sheet
 * ever opened. They do not survive a configuration change, so use it only where the view model
 * rebuilds its state from the database.
 */
@Composable
fun ScopedViewModels(key: Any?, content: @Composable () -> Unit) {
    val owner = remember(key) {
        object : ViewModelStoreOwner {
            override val viewModelStore = ViewModelStore()
        }
    }
    DisposableEffect(owner) { onDispose { owner.viewModelStore.clear() } }
    CompositionLocalProvider(LocalViewModelStoreOwner provides owner, content = content)
}

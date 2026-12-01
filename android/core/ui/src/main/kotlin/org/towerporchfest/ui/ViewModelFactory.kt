package org.towerporchfest.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * The factory behind every screen's view model: built by the app's DI graph from the entries
 * the feature :di modules contribute, and provided once at the root by the activity.
 */
val LocalViewModelFactory = staticCompositionLocalOf<ViewModelProvider.Factory> { error("No ViewModelProvider.Factory provided") }

/**
 * The view model of type [VM] for the current navigation entry, built by the DI graph. Pass
 * [extras] when the view model takes a runtime argument, and a [key] when one screen can hold
 * several of the same type.
 */
@Composable
inline fun <reified VM : ViewModel> injectedViewModel(key: String? = null, extras: CreationExtras = CreationExtras.Empty): VM =
    viewModel(key = key, factory = LocalViewModelFactory.current, extras = extras)

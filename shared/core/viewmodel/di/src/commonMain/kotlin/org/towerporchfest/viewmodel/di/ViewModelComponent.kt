package org.towerporchfest.viewmodel.di

import androidx.lifecycle.ViewModelProvider
import me.tatarka.inject.annotations.Provides
import org.towerporchfest.viewmodel.ViewModelEntry
import org.towerporchfest.viewmodel.ViewModelFactory
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesTo
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

@ContributesTo(AppScope::class)
interface ViewModelComponent {
    @Provides @SingleIn(AppScope::class)
    fun provideViewModelFactory(entries: Set<ViewModelEntry>): ViewModelProvider.Factory = ViewModelFactory(entries)
}

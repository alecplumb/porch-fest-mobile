package org.towerporchfest.data.di

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import me.tatarka.inject.annotations.Provides
import org.towerporchfest.data.local.DATABASE_NAME
import org.towerporchfest.data.local.PorchFestDatabase
import platform.Foundation.NSURLRequestReloadIgnoringLocalCacheData
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesTo
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

/** iOS's half of the data layer. */
@ContributesTo(AppScope::class)
interface IosDataComponent {
    @Provides @SingleIn(AppScope::class) fun provideSqlDriver(): SqlDriver = NativeSqliteDriver(PorchFestDatabase.Schema, DATABASE_NAME)

    @Provides @SingleIn(AppScope::class)
    fun provideHttpClientEngine(): HttpClientEngine = Darwin.create {
        configureSession {
            // The database is the cache and SyncEngine sends If-None-Match itself. Turn off
            // URLSession's own cache so it can't answer a revalidation on our behalf.
            requestCachePolicy = NSURLRequestReloadIgnoringLocalCacheData
            URLCache = null
        }
    }
}

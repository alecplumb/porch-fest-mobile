package org.towerporchfest.data.di

import app.cash.sqldelight.db.SqlDriver
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import me.tatarka.inject.annotations.Provides
import org.towerporchfest.data.EventRepository
import org.towerporchfest.data.SyncEngine
import org.towerporchfest.data.local.PorchFestDatabase
import org.towerporchfest.data.remote.PorchFestApi
import org.towerporchfest.data.remote.createHttpClient
import org.towerporchfest.model.AppConfig
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesTo
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

/**
 * The data layer's bindings. The [HttpClientEngine] and [SqlDriver] differ per platform and come
 * from the platform component beside this one; the app's component supplies [AppConfig].
 */
@ContributesTo(AppScope::class)
interface DataComponent {
    @Provides @SingleIn(AppScope::class) fun provideHttpClient(engine: HttpClientEngine): HttpClient = createHttpClient(engine)
    @Provides @SingleIn(AppScope::class) fun providePorchFestApi(client: HttpClient, config: AppConfig): PorchFestApi = PorchFestApi(client, config.baseUrl)
    @Provides @SingleIn(AppScope::class) fun provideDatabase(driver: SqlDriver): PorchFestDatabase = PorchFestDatabase(driver)
    @Provides @SingleIn(AppScope::class) fun provideEventRepository(database: PorchFestDatabase): EventRepository = EventRepository(database)
    @Provides @SingleIn(AppScope::class) fun provideSyncEngine(api: PorchFestApi, database: PorchFestDatabase): SyncEngine = SyncEngine(api, database)
}

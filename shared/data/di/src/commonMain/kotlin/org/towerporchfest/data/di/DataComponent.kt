package org.towerporchfest.data.di

import app.cash.sqldelight.db.SqlDriver
import co.touchlab.kermit.Logger
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import me.tatarka.inject.annotations.Provides
import org.towerporchfest.data.EventRepository
import org.towerporchfest.data.SyncEngine
import org.towerporchfest.data.local.PorchFestDatabase
import org.towerporchfest.data.remote.PorchFestApi
import org.towerporchfest.data.remote.createHttpClient
import org.towerporchfest.model.AppConfig
import org.towerporchfest.model.UserAgent
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesTo
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

/**
 * The data layer's bindings. The [HttpClientEngine] and [SqlDriver] differ per platform and come
 * from the platform component beside this one; the app's component supplies [AppConfig] and
 * [UserAgent].
 */
@ContributesTo(AppScope::class)
interface DataComponent {
    /**
     * The scope for work that outlives a screen, such as a sync. One child failing does not
     * cancel the others, and nothing fails silently.
     */
    @Provides @SingleIn(AppScope::class)
    fun provideAppScope(): CoroutineScope = CoroutineScope(
        SupervisorJob() + Dispatchers.Default + CoroutineName("app") +
            CoroutineExceptionHandler { _, e -> Logger.withTag("PorchFest").e(e) { "app: uncaught in the app scope" } },
    )

    @Provides @SingleIn(AppScope::class)
    fun provideHttpClient(engine: HttpClientEngine, config: AppConfig, userAgent: UserAgent): HttpClient = createHttpClient(engine, config, userAgent)

    @Provides @SingleIn(AppScope::class) fun providePorchFestApi(client: HttpClient): PorchFestApi = PorchFestApi(client)
    @Provides @SingleIn(AppScope::class) fun provideDatabase(driver: SqlDriver): PorchFestDatabase = PorchFestDatabase(driver)
    @Provides @SingleIn(AppScope::class) fun provideEventRepository(database: PorchFestDatabase): EventRepository = EventRepository(database)
    @Provides @SingleIn(AppScope::class) fun provideSyncEngine(api: PorchFestApi, database: PorchFestDatabase, scope: CoroutineScope): SyncEngine = SyncEngine(api, database, scope)
}

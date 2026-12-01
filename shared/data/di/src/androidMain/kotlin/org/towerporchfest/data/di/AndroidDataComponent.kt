package org.towerporchfest.data.di

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import me.tatarka.inject.annotations.Provides
import org.towerporchfest.data.local.DATABASE_NAME
import org.towerporchfest.data.local.PorchFestDatabase
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesTo
import software.amazon.lastmile.kotlin.inject.anvil.SingleIn

/** Android's half of the data layer. Needs a [Context] in the graph, which the app component provides. */
@ContributesTo(AppScope::class)
interface AndroidDataComponent {
    @Provides @SingleIn(AppScope::class) fun provideSqlDriver(context: Context): SqlDriver = AndroidSqliteDriver(PorchFestDatabase.Schema, context, DATABASE_NAME)
    @Provides @SingleIn(AppScope::class) fun provideHttpClientEngine(): HttpClientEngine = OkHttp.create()
}

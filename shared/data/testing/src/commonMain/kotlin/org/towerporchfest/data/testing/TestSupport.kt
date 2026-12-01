package org.towerporchfest.data.testing

import app.cash.sqldelight.db.SqlDriver
import app.cash.turbine.ReceiveTurbine
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.towerporchfest.data.EventRepository
import org.towerporchfest.data.SyncEngine
import org.towerporchfest.data.local.PorchFestDatabase
import org.towerporchfest.data.remote.PorchFestApi
import org.towerporchfest.data.remote.createHttpClient
import org.towerporchfest.model.AppConfig
import org.towerporchfest.model.UserAgent

/** A fresh in-memory database with the schema created. */
expect fun createTestDriver(): SqlDriver

/**
 * A fake backend serving [body] with [etag]. It honours If-None-Match like the real endpoint,
 * and records what each request sent. Change [body], [etag] or [failing] between syncs.
 */
class FakeServer(var body: String = Fixtures.SNAPSHOT, var etag: String = "\"v1\"") {
    var failing = false

    /** Thrown instead of answering, to stand in for a network that is down. */
    var error: Throwable? = null
    val userAgents = mutableListOf<String?>()
    val sentEtags = mutableListOf<String?>()

    val engine = MockEngine { request ->
        val sent = request.headers[HttpHeaders.IfNoneMatch]
        sentEtags += sent
        userAgents += request.headers[HttpHeaders.UserAgent]
        error?.let { throw it }
        when {
            failing -> respond("boom", HttpStatusCode.InternalServerError)
            sent == etag -> respond("", HttpStatusCode.NotModified, headersOf(HttpHeaders.ETag, etag))
            else -> respond(
                body,
                HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType to listOf("application/json"), HttpHeaders.ETag to listOf(etag)),
            )
        }
    }
}

/** The real data layer wired to a fake server and an in-memory database. */
class TestGraph(dispatcher: CoroutineDispatcher, val server: FakeServer = FakeServer()) {
    var now = 1_000L
    val database = PorchFestDatabase(createTestDriver())
    val repository = EventRepository(database, dispatcher)
    /** Stands in for the app scope; everything in it runs on the test's [dispatcher]. */
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    val syncEngine = SyncEngine(
        api = PorchFestApi(createHttpClient(server.engine, AppConfig("http://test", "test", AppConfig.DEFAULT_MAP_STYLE_URL), UserAgent("PorchFest/test"))),
        database = database,
        scope = scope,
        dispatcher = dispatcher,
        nowEpochMillis = { now },
    )
}

/** Skips intermediate states until one satisfies [predicate]; fails on Turbine's timeout. */
suspend fun <T> ReceiveTurbine<T>.awaitUntil(predicate: (T) -> Boolean): T {
    while (true) {
        val item = awaitItem()
        if (predicate(item)) return item
    }
}

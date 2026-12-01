package org.towerporchfest.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.accept
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.towerporchfest.data.log
import org.towerporchfest.model.AppConfig
import kotlin.coroutines.cancellation.CancellationException
import org.towerporchfest.model.UserAgent as AppUserAgent

internal sealed interface SnapshotResponse {
    /** The server's data matches the ETag we sent. */
    data object NotModified : SnapshotResponse
    data class Fresh(val snapshot: SnapshotDto, val etag: String?) : SnapshotResponse
}

/**
 * The one way a call to the backend fails. [kind] says what went wrong for code that cares;
 * [message] is written for the person holding the phone and is safe to show as it is.
 */
class ApiException(val kind: Kind, override val message: String, cause: Throwable? = null) : IOException(message, cause) {
    enum class Kind {
        /** No connection, DNS failure, connection refused. */
        UNREACHABLE,
        TIMEOUT,
        /** The server answered with a status that is not success. */
        HTTP,
        /** The server answered, but not with a snapshot this app can read. */
        BAD_RESPONSE,
        /** The snapshot is in a newer format than this build understands. */
        UNSUPPORTED_VERSION,
    }
}

private const val CONNECT_TIMEOUT_MILLIS = 10_000L

// The whole snapshot is one response of a few hundred kilobytes; this allows for a slow connection.
private const val REQUEST_TIMEOUT_MILLIS = 30_000L
private const val MAX_RETRIES = 2

/** Wait before the first retry; the second waits twice as long. */
private const val RETRY_BACKOFF_MILLIS = 400L

/** Lenient on purpose: an unknown key or a null where a default exists must not fail a whole sync. */
val PorchFestJson: Json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

/**
 * The app's HTTP client. Requests are relative to [AppConfig.baseUrl]. Responses are not
 * validated here ([PorchFestApi] reads the status itself, because 304 is an answer, not an
 * error) and there is no content negotiation: the snapshot is decoded by hand so its version
 * can be checked first.
 */
fun createHttpClient(engine: HttpClientEngine, config: AppConfig, userAgent: AppUserAgent): HttpClient = HttpClient(engine) {
    expectSuccess = false
    install(HttpTimeout) {
        connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
        requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
    }
    // A festival crowd makes for flaky cell data: try a dropped connection again before giving up.
    // Only failures to get an answer are retried, never an answer we didn't like; the plugin's
    // own default would also retry every 5xx, so that is turned off first.
    install(HttpRequestRetry) {
        noRetry()
        retryOnExceptionIf(maxRetries = MAX_RETRIES) { _, cause -> cause is IOException && cause !is HttpRequestTimeoutException }
        delayMillis { retry -> retry * RETRY_BACKOFF_MILLIS }
    }
    install(UserAgent) { agent = userAgent.value }
    install(Logging) {
        level = LogLevel.INFO
        logger = object : Logger {
            override fun log(message: String) = log.d { "http: $message" }
        }
    }
    defaultRequest {
        url(config.baseUrl.trimEnd('/') + "/")
        accept(ContentType.Application.Json)
    }
}

class PorchFestApi(private val client: HttpClient, private val json: Json = PorchFestJson) {
    /**
     * Fetches the full festival snapshot. Pass the ETag from the last successful fetch to get
     * [SnapshotResponse.NotModified] instead of the body when nothing has changed. The ETag is
     * handled here by hand, not by an HTTP cache, because the database is the cache.
     *
     * @throws ApiException for every failure; nothing else escapes except cancellation.
     */
    internal suspend fun fetchSnapshot(etag: String?): SnapshotResponse = read {
        val response = client.get("api/mobile/v1/snapshot") {
            if (etag != null) header(HttpHeaders.IfNoneMatch, etag)
        }
        when (response.status) {
            HttpStatusCode.NotModified -> SnapshotResponse.NotModified
            HttpStatusCode.OK -> SnapshotResponse.Fresh(decodeSnapshot(response.bodyAsText()), response.headers[HttpHeaders.ETag])
            else -> throw ApiException(ApiException.Kind.HTTP, "The server had a problem (${response.status.value}). Try again in a little while.")
        }
    }

    /** Reads the version before the rest, so a future format says "update" and not "unreadable". */
    private fun decodeSnapshot(body: String): SnapshotDto {
        val tree = json.parseToJsonElement(body)
        val version = tree.jsonObject["schema_version"]?.jsonPrimitive?.int ?: throw SerializationException("No schema_version in the snapshot")
        if (version > SUPPORTED_SCHEMA_VERSION) {
            throw ApiException(ApiException.Kind.UNSUPPORTED_VERSION, "This version of the app is out of date. Please update to see the latest schedule.")
        }
        return json.decodeFromJsonElement(SnapshotDto.serializer(), tree)
    }

    /** Turns whatever the HTTP stack or the decoder throws into an [ApiException]. */
    private inline fun <T> read(block: () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        throw e
    } catch (e: HttpRequestTimeoutException) {
        throw ApiException(ApiException.Kind.TIMEOUT, TIMEOUT_MESSAGE, e)
    } catch (e: ConnectTimeoutException) {
        throw ApiException(ApiException.Kind.TIMEOUT, TIMEOUT_MESSAGE, e)
    } catch (e: SocketTimeoutException) {
        throw ApiException(ApiException.Kind.TIMEOUT, TIMEOUT_MESSAGE, e)
    } catch (e: IOException) {
        throw ApiException(ApiException.Kind.UNREACHABLE, "Can't reach the server. Check your connection.", e)
    } catch (e: SerializationException) {
        throw ApiException(ApiException.Kind.BAD_RESPONSE, UNREADABLE_MESSAGE, e)
    } catch (e: IllegalArgumentException) {
        // What the JSON tree accessors throw when the shape is wrong (not an object, not a number).
        throw ApiException(ApiException.Kind.BAD_RESPONSE, UNREADABLE_MESSAGE, e)
    }

    internal companion object {
        /** Highest snapshot `schema_version` this build understands. */
        const val SUPPORTED_SCHEMA_VERSION = 1
        private const val TIMEOUT_MESSAGE = "The server took too long to answer. Try again in a little while."
        private const val UNREADABLE_MESSAGE = "The server sent something this app couldn't read."
    }
}

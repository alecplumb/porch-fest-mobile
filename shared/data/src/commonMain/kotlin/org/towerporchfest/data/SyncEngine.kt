package org.towerporchfest.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.towerporchfest.data.local.PorchFestDatabase
import org.towerporchfest.data.remote.ApiException
import org.towerporchfest.data.remote.PorchFestApi
import org.towerporchfest.data.remote.SnapshotDto
import org.towerporchfest.data.remote.SnapshotResponse
import org.towerporchfest.data.remote.SponsorDto
import org.towerporchfest.model.normalizeEndMinute
import org.towerporchfest.model.parseMinuteOfDay
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Clock
import org.towerporchfest.data.local.Porch_row as PorchRow

sealed interface SyncStatus {
    data object Idle : SyncStatus
    data object Syncing : SyncStatus
    /**
     * The last attempt failed; whatever was synced before is still available offline. [message]
     * is written for the user. [kind] is null when the failure was not the backend's doing.
     */
    data class Failed(val kind: ApiException.Kind?, val message: String) : SyncStatus
}

/**
 * Keeps the local database in step with the backend. Each sync is one conditional GET of the
 * whole snapshot; when the server has new data, every table is replaced in a single transaction,
 * which also removes anything deleted on the server.
 *
 * A sync runs in the app's [scope], not the caller's: leaving the screen that asked for it does
 * not abandon a half-finished download, and everyone who asks while one is running waits for
 * that same one.
 */
class SyncEngine(
    private val api: PorchFestApi,
    private val database: PorchFestDatabase,
    private val scope: CoroutineScope,
    // Blocking SQLite and the HTTP call: IO, not Default.
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val nowEpochMillis: () -> Long = { Clock.System.now().toEpochMilliseconds() },
) {
    // Guards inFlight only; the sync itself runs outside it.
    private val lock = Mutex()
    private var inFlight: Deferred<Boolean>? = null
    private val _status = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val status: StateFlow<SyncStatus> = _status.asStateFlow()

    /**
     * Brings local data up to date and returns true when it now is. Safe to call from anywhere
     * at any time: a call made while a sync is running waits for that sync and gets its result.
     * Cancelling the caller stops the waiting, not the sync.
     */
    suspend fun sync(): Boolean {
        val running = lock.withLock { inFlight?.takeIf { it.isActive } ?: scope.async { run() }.also { inFlight = it } }
        return running.await()
    }

    /** [sync] for callers with nothing to wait for, such as the app coming to the foreground. */
    fun requestSync() {
        scope.launch { sync() }
    }

    private suspend fun run(): Boolean {
        try {
            _status.value = SyncStatus.Syncing
            withContext(dispatcher) { syncOnce() }
            _status.value = SyncStatus.Idle
            return true
        } catch (e: CancellationException) {
            _status.value = SyncStatus.Idle
            throw e
        } catch (e: ApiException) {
            log.w { "sync: failed (${e.kind}): ${e.cause ?: e.message}" }
            _status.value = SyncStatus.Failed(e.kind, e.message)
            return false
        } catch (e: Exception) {
            log.e(e) { "sync: failed unexpectedly" }
            _status.value = SyncStatus.Failed(null, "Something went wrong updating the schedule.")
            return false
        }
    }

    private suspend fun syncOnce() {
        val queries = database.porchFestQueries
        val meta = queries.selectSyncMeta().executeAsOneOrNull()
        // Only send the ETag if we still hold the data it describes.
        val etag = meta?.etag?.takeIf { queries.countPerformances().executeAsOne() > 0 }

        when (val response = api.fetchSnapshot(etag)) {
            SnapshotResponse.NotModified -> queries.touchSyncMeta(nowEpochMillis())
            is SnapshotResponse.Fresh -> {
                val snapshot = response.snapshot
                replaceAll(snapshot, response.etag)
                log.i { "sync: stored ${snapshot.performances.size} performances at ${snapshot.porches.size} porches" }
            }
        }
    }

    private fun replaceAll(snapshot: SnapshotDto, etag: String?) {
        val queries = database.porchFestQueries
        database.transaction {
            queries.deletePerformances()
            queries.deleteSponsors()
            queries.deletePerformerGenres()
            queries.deletePerformers()
            queries.deletePorches()
            queries.deleteGenres()

            snapshot.genres.forEach { queries.insertGenre(it.id.toLong(), it.name, it.slug) }
            snapshot.performers.forEach { performer ->
                queries.insertPerformer(
                    id = performer.id,
                    slug = performer.slug,
                    name = performer.name,
                    bio = performer.bio,
                    link = performer.link,
                    image_url = performer.imageUrl,
                )
                performer.genreIds.forEach { queries.insertPerformerGenre(performer.id, it.toLong()) }
            }
            snapshot.porches.forEach { porch ->
                queries.insertPorch(
                    PorchRow(
                        id = porch.id,
                        slug = porch.slug,
                        name = porch.name,
                        number = porch.number?.toLong(),
                        description = porch.description,
                        street_address = porch.streetAddress,
                        city = porch.city,
                        lat = porch.lat,
                        lng = porch.lng,
                        image_url = porch.imageUrl,
                        sponsor_name = porch.sponsor?.name,
                        sponsor_level = porch.sponsor?.level?.toLong(),
                        sponsor_website = porch.sponsor?.website,
                        sponsor_logo_url = porch.sponsor?.logoUrl,
                        sponsored = porch.sponsored,
                        vendor = porch.vendor,
                        childrens_activities = porch.childrensActivities,
                        after_party = porch.afterParty,
                        parking = porch.parking,
                        info_booth = porch.infoBooth,
                        porta_potty = porch.portaPotty,
                        drinking_water = porch.drinkingWater,
                        bicycle_repair = porch.bicycleRepair,
                    )
                )
            }
            snapshot.performances.forEach { performance ->
                val start = parseMinuteOfDay(performance.startTime)
                queries.insertPerformance(
                    id = performance.id,
                    porch_id = performance.porchId,
                    performer_id = performance.performerId,
                    start_minute = start.toLong(),
                    end_minute = normalizeEndMinute(start, parseMinuteOfDay(performance.endTime)).toLong(),
                )
            }
            insertSponsors(snapshot)
            queries.saveSyncMeta(etag, nowEpochMillis())
        }
    }

    /**
     * The one place that decides where the sponsor list comes from. A server that sends the
     * snapshot's `sponsors` list is the source of truth. An older server only attaches sponsors
     * to porches, so the list is rebuilt from those; it then lacks sponsors without a porch.
     */
    private fun insertSponsors(snapshot: SnapshotDto) {
        val queries = database.porchFestQueries
        val fromServer = snapshot.sponsors
        if (fromServer != null) {
            fromServer.forEach { sponsor ->
                queries.insertSponsor(
                    id = sponsor.id.toString(),
                    name = sponsor.name,
                    level = sponsor.level.toLong(),
                    website = normalizeWebsite(sponsor.website),
                    logo_url = sponsor.logoUrl,
                    porch_id = sponsor.porchId,
                )
            }
            return
        }
        snapshot.porches.forEach { porch ->
            val sponsor = porch.sponsor ?: return@forEach
            queries.insertSponsor(
                id = "porch:${porch.id}",
                name = sponsor.name,
                level = (sponsor.level ?: SponsorDto.DEFAULT_LEVEL).toLong(),
                website = normalizeWebsite(sponsor.website),
                logo_url = sponsor.logoUrl,
                porch_id = porch.id,
            )
        }
    }
}

/**
 * Sponsor websites are typed into the backend by hand and often lack a scheme ("www.example.org"),
 * which neither platform will open. Assume https for those; blank stays blank.
 */
internal fun normalizeWebsite(raw: String?): String {
    val trimmed = raw.orEmpty().trim()
    return if (trimmed.isEmpty() || "://" in trimmed) trimmed else "https://$trimmed"
}

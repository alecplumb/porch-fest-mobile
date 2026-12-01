package org.towerporchfest.data

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import org.towerporchfest.data.remote.ApiException
import org.towerporchfest.data.testing.FakeServer
import org.towerporchfest.data.testing.Fixtures
import org.towerporchfest.data.testing.TestGraph
import org.towerporchfest.model.Amenity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SyncEngineTest {
    @Test
    fun `first sync stores the snapshot`() = runTest {
        val graph = TestGraph(UnconfinedTestDispatcher(testScheduler))

        assertTrue(graph.syncEngine.sync())

        assertEquals(listOf<String?>(null), graph.server.sentEtags)
        assertEquals(3, graph.repository.schedule(ScheduleFilter()).first().size)
        assertEquals(1_000L, graph.repository.lastSyncedAt().first())
        assertIs<SyncStatus.Idle>(graph.syncEngine.status.value)

        val porch = graph.repository.porch("porch-blue").first()!!
        assertEquals("#7 Blue Porch", porch.label)
        assertEquals("Tower Yoga", porch.sponsorName)
        assertEquals(listOf(Amenity.PARKING, Amenity.RESTROOM), porch.amenities)
    }

    @Test
    fun `sponsors come from the server list including those without aporch`() = runTest {
        val graph = TestGraph(UnconfinedTestDispatcher(testScheduler))
        graph.syncEngine.sync()

        val sponsors = graph.repository.sponsors().first()

        // Ordered by level, then name.
        assertEquals(listOf("Valley Radio", "Tower Yoga", "alpha Print"), sponsors.map { it.name })
        assertEquals(listOf(0, 2, 2), sponsors.map { it.level })
        assertNull(sponsors[0].porchId)
        assertEquals("porch-blue", sponsors[1].porchId)
        assertEquals("", sponsors[1].website)
        assertNull(sponsors[2].logoUrl)
    }

    @Test
    fun `without aserver list sponsors are derived from porches`() = runTest {
        // No "sponsors" key at all, like a backend that predates the list.
        val server = FakeServer(body = Fixtures.SNAPSHOT_WITHOUT_SPONSOR_LIST)
        val graph = TestGraph(UnconfinedTestDispatcher(testScheduler), server)
        graph.syncEngine.sync()

        val sponsors = graph.repository.sponsors().first()

        assertEquals(listOf("Tower Yoga"), sponsors.map { it.name })
        assertEquals("porch-blue", sponsors.single().porchId)
        assertEquals(2, sponsors.single().level)
    }

    @Test
    fun `second sync sends the etag and keeps data on not modified`() = runTest {
        val graph = TestGraph(UnconfinedTestDispatcher(testScheduler))
        graph.syncEngine.sync()

        graph.now = 2_000L
        assertTrue(graph.syncEngine.sync())

        assertEquals(listOf(null, "\"v1\""), graph.server.sentEtags)
        assertEquals(3, graph.repository.schedule(ScheduleFilter()).first().size)
        assertEquals(2_000L, graph.repository.lastSyncedAt().first())
    }

    @Test
    fun `new snapshot replaces everything including deleted rows`() = runTest {
        val graph = TestGraph(UnconfinedTestDispatcher(testScheduler))
        graph.syncEngine.sync()

        graph.server.body = Fixtures.SNAPSHOT_V2
        graph.server.etag = "\"v2\""
        assertTrue(graph.syncEngine.sync())

        val schedule = graph.repository.schedule(ScheduleFilter()).first()
        assertEquals(listOf("perf-1"), schedule.map { it.performanceId })
        assertEquals("3:00 PM – 3:45 PM", schedule.single().timeRange)
        assertEquals(listOf("Rock"), graph.repository.genres().first().map { it.name })
        assertNull(graph.repository.porch("porch-plain").first())
        assertEquals(1, graph.repository.mapPins().first().size)
    }

    @Test
    fun `failed sync reports the error and keeps offline data`() = runTest {
        val graph = TestGraph(UnconfinedTestDispatcher(testScheduler))
        graph.syncEngine.sync()

        graph.server.failing = true
        assertFalse(graph.syncEngine.sync())

        assertIs<SyncStatus.Failed>(graph.syncEngine.status.value)
        assertEquals(3, graph.repository.schedule(ScheduleFilter()).first().size)

        graph.server.failing = false
        assertTrue(graph.syncEngine.sync())
        assertIs<SyncStatus.Idle>(graph.syncEngine.status.value)
    }

    @Test
    fun `snapshot from anewer schema is rejected without touching data`() = runTest {
        val graph = TestGraph(UnconfinedTestDispatcher(testScheduler))
        graph.syncEngine.sync()

        graph.server.body = Fixtures.FUTURE_SCHEMA
        graph.server.etag = "\"v99\""
        assertFalse(graph.syncEngine.sync())

        val status = assertIs<SyncStatus.Failed>(graph.syncEngine.status.value)
        assertTrue("update" in status.message)
        assertEquals(3, graph.repository.schedule(ScheduleFilter()).first().size)
    }

    @Test fun `a snapshot from a newer schema is reported as needing an update`() = runTest {
        val graph = TestGraph(UnconfinedTestDispatcher(testScheduler), FakeServer(body = Fixtures.FUTURE_SCHEMA))

        assertFalse(graph.syncEngine.sync())

        assertEquals(ApiException.Kind.UNSUPPORTED_VERSION, assertIs<SyncStatus.Failed>(graph.syncEngine.status.value).kind)
    }

    @Test fun `a network that is down is retried twice then reported as unreachable`() = runTest {
        val graph = TestGraph(UnconfinedTestDispatcher(testScheduler))
        graph.server.error = IOException("no route to host")

        assertFalse(graph.syncEngine.sync())

        assertEquals(3, graph.server.sentEtags.size)
        val failed = assertIs<SyncStatus.Failed>(graph.syncEngine.status.value)
        assertEquals(ApiException.Kind.UNREACHABLE, failed.kind)
        // Written for the user: none of the exception's own text leaks through.
        assertFalse("route" in failed.message)
    }

    @Test fun `a server error is not retried and carries its kind`() = runTest {
        val graph = TestGraph(UnconfinedTestDispatcher(testScheduler)).also { it.server.failing = true }

        assertFalse(graph.syncEngine.sync())

        assertEquals(1, graph.server.sentEtags.size)
        assertEquals(ApiException.Kind.HTTP, assertIs<SyncStatus.Failed>(graph.syncEngine.status.value).kind)
    }

    @Test fun `a body that is not a snapshot is a bad response`() = runTest {
        for (body in listOf("<html>captive portal</html>", "[]", """{"genres": []}""")) {
            val graph = TestGraph(UnconfinedTestDispatcher(testScheduler), FakeServer(body = body))

            assertFalse(graph.syncEngine.sync())

            assertEquals(ApiException.Kind.BAD_RESPONSE, assertIs<SyncStatus.Failed>(graph.syncEngine.status.value).kind, body)
        }
    }

    @Test fun `a null where the snapshot has a default does not fail the sync`() = runTest {
        val body = Fixtures.SNAPSHOT.replace(""""name": "Blue Porch"""", """"name": null""")
        val graph = TestGraph(UnconfinedTestDispatcher(testScheduler), FakeServer(body = body))

        assertTrue(graph.syncEngine.sync())

        assertEquals("#7 123 Olive Ave", graph.repository.porch("porch-blue").first()!!.label)
    }

    @Test fun `callers during a sync share it and requests name the app`() = runTest {
        // A standard dispatcher, so the first sync is still queued when the second caller arrives.
        val graph = TestGraph(StandardTestDispatcher(testScheduler))

        val first = async { graph.syncEngine.sync() }
        val second = async { graph.syncEngine.sync() }

        assertTrue(first.await())
        assertTrue(second.await())
        assertEquals(1, graph.server.sentEtags.size)
        assertEquals(listOf<String?>("PorchFest/test"), graph.server.userAgents)
    }

    @Test fun `a sponsor website without a scheme is given https`() {
        assertEquals("https://www.example.org", normalizeWebsite(" www.example.org "))
        assertEquals("http://example.org", normalizeWebsite("http://example.org"))
        assertEquals("", normalizeWebsite(null))
        assertEquals("", normalizeWebsite("  "))
    }
}

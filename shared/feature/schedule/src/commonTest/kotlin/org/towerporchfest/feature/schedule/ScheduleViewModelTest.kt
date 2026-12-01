package org.towerporchfest.feature.schedule

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.towerporchfest.data.SyncStatus
import org.towerporchfest.data.testing.TestGraph
import org.towerporchfest.data.testing.awaitUntil
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `starts empty then shows sections after refresh`() = runTest(dispatcher) {
        val graph = TestGraph(dispatcher)
        val viewModel = ScheduleViewModel(graph.repository, graph.syncEngine)

        viewModel.state.test {
            assertEquals(ScheduleUiState(), awaitItem())

            viewModel.refresh()
            val loaded = awaitUntil { it.sections.isNotEmpty() && it.genres.isNotEmpty() && !it.isRefreshing }

            assertEquals(listOf("1:00 PM", "11:30 PM"), loaded.sections.map { it.title })
            assertEquals(listOf(2, 1), loaded.sections.map { it.items.size })
            assertEquals(listOf("Folk", "Rock"), loaded.genres.map { it.name })
            assertEquals(1_000L, loaded.lastSyncedAtEpochMillis)
            assertFalse(loaded.hasNoData)
            assertFalse(loaded.isRefreshing)
        }
    }

    @Test
    fun `genre and search filters narrow the schedule`() = runTest(dispatcher) {
        val graph = TestGraph(dispatcher).also { it.syncEngine.sync() }
        val viewModel = ScheduleViewModel(graph.repository, graph.syncEngine)

        viewModel.state.test {
            val folk = awaitUntil { it.genres.isNotEmpty() }.genres.first { it.name == "Folk" }

            viewModel.selectGenre(folk)
            var state = awaitUntil { it.selectedGenre == folk && it.sections.sumOf { s -> s.items.size } == 1 }
            assertEquals(listOf("perf-1"), state.sections.flatMap { it.items }.map { it.performanceId })
            assertEquals(folk, state.selectedGenre)
            assertTrue(state.isFiltered)

            viewModel.selectGenre(null)
            viewModel.setSearch("wishon")
            state = awaitUntil { it.search == "wishon" && it.selectedGenre == null && it.sections.sumOf { s -> s.items.size } == 2 }
            assertEquals(listOf("perf-2", "perf-3"), state.sections.flatMap { it.items }.map { it.performanceId })
            assertEquals("wishon", state.search)
        }
    }

    @Test
    fun `offline with nothing synced reports no data and the failure`() = runTest(dispatcher) {
        val graph = TestGraph(dispatcher).also { it.server.failing = true }
        val viewModel = ScheduleViewModel(graph.repository, graph.syncEngine)

        viewModel.state.test {
            viewModel.refresh()
            val state = awaitUntil { it.sync is SyncStatus.Failed }
            assertTrue(state.hasNoData)
        }
    }
}

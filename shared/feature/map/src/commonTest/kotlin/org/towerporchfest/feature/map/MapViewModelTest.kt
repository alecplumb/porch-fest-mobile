package org.towerporchfest.feature.map

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.towerporchfest.data.testing.Fixtures
import org.towerporchfest.data.testing.TestGraph
import org.towerporchfest.data.testing.awaitUntil
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class MapViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `map selection is dropped when async removes the porch`() = runTest(dispatcher) {
        val graph = TestGraph(dispatcher).also { it.syncEngine.sync() }
        val viewModel = MapViewModel(graph.repository, graph.syncEngine)

        viewModel.state.test {
            viewModel.selectPorch("porch-plain")
            awaitUntil { it.selectedPorchId == "porch-plain" }

            graph.server.body = Fixtures.SNAPSHOT_V2
            graph.server.etag = "\"v2\""
            graph.syncEngine.sync()

            val state = awaitUntil { it.pins.size == 1 }
            assertEquals(listOf("porch-blue"), state.pins.map { it.porchId })
            assertEquals(null, state.selectedPorchId)
        }
    }
}

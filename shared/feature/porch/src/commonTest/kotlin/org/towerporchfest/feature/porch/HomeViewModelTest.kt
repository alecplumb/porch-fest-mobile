package org.towerporchfest.feature.porch

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.towerporchfest.data.testing.TestGraph
import org.towerporchfest.data.testing.awaitUntil
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `home groups sponsors by tier with website headings`() = runTest(dispatcher) {
        val graph = TestGraph(dispatcher).also { it.syncEngine.sync() }
        val viewModel = HomeViewModel(graph.repository, graph.syncEngine)

        viewModel.state.test {
            val state = awaitUntil { it.sponsorGroups.size == 2 }

            assertEquals(listOf("Event Sponsor", "Platinum Sponsors"), state.sponsorGroups.map { it.title })
            // Within a tier, names sort without regard to case.
            assertEquals(listOf("alpha Print", "Tower Yoga"), state.sponsorGroups[1].sponsors.map { it.name })
        }
    }
}

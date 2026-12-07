package com.tufdora.visitasexpress.ui.visits

import androidx.lifecycle.SavedStateHandle
import com.tufdora.visitasexpress.MainDispatcherRule
import com.tufdora.visitasexpress.data.FakeUserPreferencesRepository
import com.tufdora.visitasexpress.data.InMemoryVisitRepository
import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitFilter
import com.tufdora.visitasexpress.model.VisitStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VisitsListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val seed = listOf(
        Visit(
            id = "1",
            title = "Caldera Norte",
            phone = "+5491145821034",
            scheduledAt = "07/12/2026 16:30",
            notes = "Manómetro",
            status = VisitStatus.PENDIENTE,
        ),
        Visit(
            id = "2",
            title = "Aire Sur",
            phone = "+5491141239980",
            scheduledAt = "06/12/2026 11:00",
            notes = "Filtros",
            status = VisitStatus.COMPLETADA,
        ),
    )

    @Test
    fun restoresPersistedFilterAndSavedSearchQueryAcrossProcessDeath() = runTest {
        val repository = InMemoryVisitRepository(seed)
        val preferences = FakeUserPreferencesRepository(initialFilter = VisitFilter.COMPLETADAS)
        val restoredHandle = SavedStateHandle(mapOf("visits_search_query" to "sur"))
        val viewModel = VisitsListViewModel(restoredHandle, repository, preferences)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val state = viewModel.uiState.value
        assertEquals(VisitFilter.COMPLETADAS, state.selectedFilter)
        assertEquals("sur", state.query)
        assertEquals(listOf("2"), state.visits.map { it.id })
        assertEquals(2, state.totalCount)
    }

    @Test
    fun onFilterSelected_persistsFilterAndUpdatesFilteredVisits() = runTest {
        val repository = InMemoryVisitRepository(seed)
        val preferences = FakeUserPreferencesRepository(initialFilter = VisitFilter.TODAS)
        val viewModel = VisitsListViewModel(SavedStateHandle(), repository, preferences)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        viewModel.onFilterSelected(VisitFilter.PENDIENTES)

        val state = viewModel.uiState.value
        assertEquals(VisitFilter.PENDIENTES, state.selectedFilter)
        assertEquals(listOf("1"), state.visits.map { it.id })
    }

    @Test
    fun onToggleVisitStatus_updatesFilteredListReactively() = runTest {
        val repository = InMemoryVisitRepository(seed)
        val preferences = FakeUserPreferencesRepository(initialFilter = VisitFilter.PENDIENTES)
        val viewModel = VisitsListViewModel(SavedStateHandle(), repository, preferences)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        assertEquals(listOf("1"), viewModel.uiState.value.visits.map { it.id })

        viewModel.onToggleVisitStatus("1")

        assertEquals(emptyList<Visit>(), viewModel.uiState.value.visits)
    }
}

package com.tufdora.visitasexpress.ui.visits

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tufdora.visitasexpress.VisitasExpressApplication
import com.tufdora.visitasexpress.data.UserPreferencesRepository
import com.tufdora.visitasexpress.data.VisitRepository
import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitFilter
import com.tufdora.visitasexpress.model.VisitStatus
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Estado inmutable observado por la pantalla de listado de visitas (UDF).
 */
data class VisitsListUiState(
    val query: String = "",
    val selectedFilter: VisitFilter = VisitFilter.TODAS,
    val visits: List<Visit> = emptyList(),
    val totalCount: Int = 0,
)

/**
 * ViewModel de la pantalla principal: combina las visitas del repositorio con búsqueda
 * en [SavedStateHandle] y filtro persistido en [UserPreferencesRepository].
 */
class VisitsListViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: VisitRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {

    private val searchQuery = savedStateHandle.getStateFlow(KEY_SEARCH_QUERY, "")

    val uiState: StateFlow<VisitsListUiState> = combine(
        repository.visits,
        searchQuery,
        preferencesRepository.selectedFilter,
    ) { allVisits, query, filter ->
        buildUiState(allVisits, query, filter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildUiState(
            allVisits = repository.visits.value,
            query = searchQuery.value,
            filter = VisitFilter.TODAS,
        ),
    )

    fun onQueryChange(newQuery: String) {
        savedStateHandle[KEY_SEARCH_QUERY] = newQuery
    }

    fun onFilterSelected(filter: VisitFilter) {
        viewModelScope.launch {
            preferencesRepository.setSelectedFilter(filter)
        }
    }

    fun onToggleVisitStatus(visitId: String) {
        repository.toggleStatus(visitId)
    }

    private fun buildUiState(
        allVisits: List<Visit>,
        query: String,
        filter: VisitFilter,
    ): VisitsListUiState {
        val normalizedQuery = query.trim()
        val filteredVisits = allVisits.filter { visit ->
            matchesFilter(visit, filter) && matchesQuery(visit, normalizedQuery)
        }
        return VisitsListUiState(
            query = query,
            selectedFilter = filter,
            visits = filteredVisits,
            totalCount = allVisits.size,
        )
    }

    private fun matchesFilter(visit: Visit, filter: VisitFilter): Boolean =
        when (filter) {
            VisitFilter.TODAS -> true
            VisitFilter.PENDIENTES -> visit.status == VisitStatus.PENDIENTE
            VisitFilter.COMPLETADAS -> visit.status == VisitStatus.COMPLETADA
        }

    private fun matchesQuery(visit: Visit, normalizedQuery: String): Boolean {
        if (normalizedQuery.isEmpty()) return true
        return visit.title.contains(normalizedQuery, ignoreCase = true) ||
            visit.phone.contains(normalizedQuery, ignoreCase = true) ||
            visit.scheduledAt.contains(normalizedQuery, ignoreCase = true) ||
            visit.notes.contains(normalizedQuery, ignoreCase = true)
    }

    companion object {
        private const val KEY_SEARCH_QUERY = "visits_search_query"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as VisitasExpressApplication
                VisitsListViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = app.visitRepository,
                    preferencesRepository = app.userPreferencesRepository,
                )
            }
        }
    }
}

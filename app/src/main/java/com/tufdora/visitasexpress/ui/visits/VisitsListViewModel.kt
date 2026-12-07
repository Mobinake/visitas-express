package com.tufdora.visitasexpress.ui.visits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tufdora.visitasexpress.VisitasExpressApplication
import com.tufdora.visitasexpress.data.VisitRepository
import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Opciones de filtrado por estado disponibles en la lista principal.
 */
enum class VisitFilter(val label: String) {
    TODAS("Todas"),
    PENDIENTES("Pendientes"),
    COMPLETADAS("Completadas"),
}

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
 * ViewModel de la pantalla principal: combina las visitas del repositorio con búsqueda y filtro.
 */
class VisitsListViewModel(
    private val repository: VisitRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(VisitFilter.TODAS)

    val uiState: StateFlow<VisitsListUiState> = combine(
        repository.visits,
        searchQuery,
        selectedFilter,
    ) { allVisits, query, filter ->
        val normalizedQuery = query.trim()
        val filteredVisits = allVisits.filter { visit ->
            matchesFilter(visit, filter) && matchesQuery(visit, normalizedQuery)
        }
        VisitsListUiState(
            query = query,
            selectedFilter = filter,
            visits = filteredVisits,
            totalCount = allVisits.size,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = VisitsListUiState(
            visits = repository.visits.value,
            totalCount = repository.visits.value.size,
        ),
    )

    fun onQueryChange(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onFilterSelected(filter: VisitFilter) {
        selectedFilter.value = filter
    }

    fun onToggleVisitStatus(visitId: String) {
        repository.toggleStatus(visitId)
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
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as VisitasExpressApplication
                VisitsListViewModel(app.visitRepository)
            }
        }
    }
}

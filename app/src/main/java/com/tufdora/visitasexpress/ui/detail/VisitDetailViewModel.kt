package com.tufdora.visitasexpress.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.tufdora.visitasexpress.VisitasExpressApplication
import com.tufdora.visitasexpress.data.VisitRepository
import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.navigation.VisitDetailDestination
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Estado exhaustivo de la pantalla de detalle de una visita.
 */
sealed interface VisitDetailUiState {
    data class Found(val visit: Visit) : VisitDetailUiState
    data object NotFound : VisitDetailUiState
}

/**
 * ViewModel del detalle: extrae `visitId` de [SavedStateHandle] y observa la visita en tiempo real.
 */
class VisitDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: VisitRepository,
) : ViewModel() {

    private val visitId: String = savedStateHandle.toRoute<VisitDetailDestination>().visitId

    val uiState: StateFlow<VisitDetailUiState> = repository.visits
        .map { visits -> visits.toDetailUiState(visitId) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = repository.visits.value.toDetailUiState(visitId),
        )

    fun onToggleStatus() {
        repository.toggleStatus(visitId)
    }

    private fun List<Visit>.toDetailUiState(targetId: String): VisitDetailUiState =
        find { it.id == targetId }
            ?.let { VisitDetailUiState.Found(it) }
            ?: VisitDetailUiState.NotFound

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as VisitasExpressApplication
                VisitDetailViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = app.visitRepository,
                )
            }
        }
    }
}

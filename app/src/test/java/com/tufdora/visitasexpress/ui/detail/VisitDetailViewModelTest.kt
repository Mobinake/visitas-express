package com.tufdora.visitasexpress.ui.detail

import com.tufdora.visitasexpress.MainDispatcherRule
import com.tufdora.visitasexpress.data.InMemoryVisitRepository
import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VisitDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sampleVisit = Visit(
        id = "visit-1",
        title = "Revisión técnica",
        phone = "+5491145821034",
        scheduledAt = "07/12/2026 16:30",
        status = VisitStatus.PENDIENTE,
    )

    @Test
    fun existingVisit_emitsFoundAndReflectsStatusToggle() = runTest {
        val repository = InMemoryVisitRepository(listOf(sampleVisit))
        val viewModel = VisitDetailViewModel("visit-1", repository)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }

        val initial = viewModel.uiState.value
        assertTrue(initial is VisitDetailUiState.Found)
        assertEquals(VisitStatus.PENDIENTE, (initial as VisitDetailUiState.Found).visit.status)

        viewModel.onToggleStatus()

        val updated = viewModel.uiState.value as VisitDetailUiState.Found
        assertEquals(VisitStatus.COMPLETADA, updated.visit.status)
    }

    @Test
    fun missingVisit_emitsNotFound() = runTest {
        val repository = InMemoryVisitRepository(listOf(sampleVisit))
        val viewModel = VisitDetailViewModel("unknown-id", repository)

        assertEquals(VisitDetailUiState.NotFound, viewModel.uiState.value)
    }
}

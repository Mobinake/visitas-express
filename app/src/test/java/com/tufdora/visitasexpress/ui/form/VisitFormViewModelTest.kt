package com.tufdora.visitasexpress.ui.form

import androidx.lifecycle.SavedStateHandle
import com.tufdora.visitasexpress.data.InMemoryVisitRepository
import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitStatus
import com.tufdora.visitasexpress.util.localDateToUtcMillis
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VisitFormViewModelTest {

    private val existingVisit = Visit(
        id = "visit-1",
        title = "Caldera original",
        phone = "+5491145821034",
        scheduledAt = "07/12/2026 16:30",
        notes = "Nota original",
        status = VisitStatus.PENDIENTE,
    )

    @Test
    fun createMode_defaultsToTodayAtTen_allowsEditingAndPreventsDoubleSave() {
        val repository = InMemoryVisitRepository(emptyList())
        val today = LocalDate.of(2026, 12, 7)
        val viewModel = VisitFormViewModel(
            savedStateHandle = SavedStateHandle(),
            repository = repository,
            editingVisitId = null,
            todayProvider = { today },
        )

        assertEquals("07/12/2026", viewModel.uiState.value.dateDisplay)
        assertEquals("10:00", viewModel.uiState.value.timeDisplay)
        assertNull(viewModel.uiState.value.dateError)
        assertFalse(viewModel.uiState.value.isFormValid)

        viewModel.onDatePickerDismissed()
        assertNull(viewModel.uiState.value.dateError)

        viewModel.onTitleChange("Ab")
        assertNotNull(viewModel.uiState.value.titleError)

        viewModel.onTitleChange("Nueva visita")
        viewModel.onPhoneChange("1234")
        assertNotNull(viewModel.uiState.value.phoneError)

        viewModel.onPhoneChange("+5491155551234")
        viewModel.onDateSelected(localDateToUtcMillis(LocalDate.of(2026, 12, 15)))
        viewModel.onTimeSelected(14, 45)
        viewModel.onNotesChange("  Traer repuesto  ")

        assertEquals("15/12/2026", viewModel.uiState.value.dateDisplay)
        assertEquals("14:45", viewModel.uiState.value.timeDisplay)
        assertTrue(viewModel.uiState.value.isFormValid)

        assertTrue(viewModel.onSaveClick())
        assertFalse(viewModel.onSaveClick())
        assertEquals(1, repository.visits.value.size)
        assertEquals("15/12/2026 14:45", repository.visits.value.first().scheduledAt)
        assertEquals("Traer repuesto", repository.visits.value.first().notes)
    }

    @Test
    fun editMode_restoresSavedDraftInsteadOfOverwritingAfterProcessDeath() {
        val repository = InMemoryVisitRepository(listOf(existingVisit))
        val processDeathHandle = SavedStateHandle(
            mapOf(
                "form_initialized" to true,
                "form_target_missing" to false,
                "form_title" to "Borrador recuperado",
                "form_phone" to "+5491199990000",
                "form_date_iso" to "2026-12-20",
                "form_hour" to 18,
                "form_minute" to 15,
                "form_notes" to "Editado antes de kill",
                "form_status" to VisitStatus.COMPLETADA.name,
            ),
        )

        val viewModel = VisitFormViewModel(
            savedStateHandle = processDeathHandle,
            repository = repository,
            editingVisitId = "visit-1",
        )

        val state = viewModel.uiState.value
        assertTrue(state.isEditing)
        assertEquals("Borrador recuperado", state.title)
        assertEquals("20/12/2026", state.dateDisplay)
        assertEquals("18:15", state.timeDisplay)
        assertEquals(VisitStatus.COMPLETADA, state.status)
        assertTrue(state.isFormValid)
    }

    @Test
    fun editMode_unknownId_marksTargetMissing() {
        val repository = InMemoryVisitRepository(listOf(existingVisit))
        val viewModel = VisitFormViewModel(SavedStateHandle(), repository, editingVisitId = "missing")

        assertTrue(viewModel.uiState.value.isTargetMissing)
        assertFalse(viewModel.uiState.value.isFormValid)
    }
}

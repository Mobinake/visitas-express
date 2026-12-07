package com.tufdora.visitasexpress.ui.form

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import com.tufdora.visitasexpress.VisitasExpressApplication
import com.tufdora.visitasexpress.data.VisitRepository
import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitStatus
import com.tufdora.visitasexpress.navigation.VisitFormDestination
import com.tufdora.visitasexpress.util.DEFAULT_VISIT_HOUR
import com.tufdora.visitasexpress.util.DEFAULT_VISIT_MINUTE
import com.tufdora.visitasexpress.util.formatDisplayDate
import com.tufdora.visitasexpress.util.formatDisplayTime
import com.tufdora.visitasexpress.util.formatScheduledAt
import com.tufdora.visitasexpress.util.localDateToUtcMillis
import com.tufdora.visitasexpress.util.parseScheduledAt
import com.tufdora.visitasexpress.util.utcMillisToLocalDate
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Estado inmutable del formulario de alta/edición con fecha/hora estructuradas y errores por campo.
 */
data class VisitFormUiState(
    val isEditing: Boolean = false,
    val title: String = "",
    val phone: String = "",
    val dateDisplay: String = "",
    val selectedDateUtcMillis: Long? = null,
    val selectedHour: Int = DEFAULT_VISIT_HOUR,
    val selectedMinute: Int = DEFAULT_VISIT_MINUTE,
    val timeDisplay: String = formatDisplayTime(DEFAULT_VISIT_HOUR, DEFAULT_VISIT_MINUTE),
    val notes: String = "",
    val status: VisitStatus = VisitStatus.PENDIENTE,
    val titleError: String? = null,
    val phoneError: String? = null,
    val dateError: String? = null,
    val isFormValid: Boolean = false,
    val isTargetMissing: Boolean = false,
)

/**
 * ViewModel del formulario de visita: valida en tiempo real y persiste el borrador
 * (incluyendo fecha y hora seleccionadas) en [SavedStateHandle].
 */
class VisitFormViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: VisitRepository,
    private val editingVisitId: String? = null,
    private val todayProvider: () -> LocalDate = LocalDate::now,
) : ViewModel() {

    private var hasSaved: Boolean = false

    init {
        initializeDraftIfNeeded()
    }

    private val _uiState = MutableStateFlow(buildUiStateFromHandle())
    val uiState: StateFlow<VisitFormUiState> = _uiState.asStateFlow()

    fun onTitleChange(newTitle: String) {
        updateField(KEY_TITLE, newTitle, touchedKey = KEY_TITLE_TOUCHED)
    }

    fun onPhoneChange(newPhone: String) {
        updateField(KEY_PHONE, newPhone, touchedKey = KEY_PHONE_TOUCHED)
    }

    fun onDateSelected(utcMillis: Long) {
        val selectedDate = utcMillisToLocalDate(utcMillis)
        savedStateHandle[KEY_DATE_ISO] = selectedDate.toString()
        savedStateHandle[KEY_DATE_TOUCHED] = true
        _uiState.value = buildUiStateFromHandle()
    }

    fun onDatePickerDismissed() {
        if (savedStateHandle.get<String>(KEY_DATE_ISO).isNullOrBlank()) {
            savedStateHandle[KEY_DATE_TOUCHED] = true
            _uiState.value = buildUiStateFromHandle()
        }
    }

    fun onTimeSelected(hour: Int, minute: Int) {
        savedStateHandle[KEY_HOUR] = hour.coerceIn(0, 23)
        savedStateHandle[KEY_MINUTE] = minute.coerceIn(0, 59)
        _uiState.value = buildUiStateFromHandle()
    }

    fun onNotesChange(newNotes: String) {
        updateField(KEY_NOTES, newNotes)
    }

    fun onStatusChange(newStatus: VisitStatus) {
        updateField(KEY_STATUS, newStatus.name)
    }

    /**
     * Valida el formulario completo y persiste la visita una sola vez en el repositorio.
     */
    fun onSaveClick(): Boolean {
        if (hasSaved) return false

        val current = _uiState.value
        val selectedDate = parseDateIso(savedStateHandle.get<String>(KEY_DATE_ISO).orEmpty())
        if (!current.isFormValid || selectedDate == null) {
            savedStateHandle[KEY_TITLE_TOUCHED] = true
            savedStateHandle[KEY_PHONE_TOUCHED] = true
            savedStateHandle[KEY_DATE_TOUCHED] = true
            _uiState.value = buildUiStateFromHandle()
            return false
        }

        val scheduledAt = formatScheduledAt(
            date = selectedDate,
            hour = current.selectedHour,
            minute = current.selectedMinute,
        )
        val visit = Visit(
            id = editingVisitId ?: "visit-${UUID.randomUUID()}",
            title = current.title.trim(),
            phone = current.phone.trim(),
            scheduledAt = scheduledAt,
            notes = current.notes.trim(),
            status = current.status,
        )
        hasSaved = true
        repository.saveVisit(visit)
        return true
    }

    private fun initializeDraftIfNeeded() {
        if (savedStateHandle.get<Boolean>(KEY_INITIALIZED) == true) return

        val targetId = editingVisitId
        if (targetId != null) {
            val existing = repository.getVisitById(targetId)
            if (existing != null) {
                val parsed = parseScheduledAt(existing.scheduledAt)
                savedStateHandle[KEY_TITLE] = existing.title
                savedStateHandle[KEY_PHONE] = existing.phone
                savedStateHandle[KEY_DATE_ISO] = parsed?.date?.toString().orEmpty()
                savedStateHandle[KEY_HOUR] = parsed?.hour ?: DEFAULT_VISIT_HOUR
                savedStateHandle[KEY_MINUTE] = parsed?.minute ?: DEFAULT_VISIT_MINUTE
                savedStateHandle[KEY_NOTES] = existing.notes
                savedStateHandle[KEY_STATUS] = existing.status.name
                savedStateHandle[KEY_TARGET_MISSING] = false
            } else {
                savedStateHandle[KEY_TARGET_MISSING] = true
            }
        } else {
            savedStateHandle[KEY_DATE_ISO] = todayProvider().toString()
            savedStateHandle[KEY_HOUR] = DEFAULT_VISIT_HOUR
            savedStateHandle[KEY_MINUTE] = DEFAULT_VISIT_MINUTE
            savedStateHandle[KEY_STATUS] = VisitStatus.PENDIENTE.name
            savedStateHandle[KEY_TARGET_MISSING] = false
        }
        savedStateHandle[KEY_INITIALIZED] = true
    }

    private fun updateField(key: String, value: String, touchedKey: String? = null) {
        savedStateHandle[key] = value
        if (touchedKey != null) {
            savedStateHandle[touchedKey] = true
        }
        _uiState.value = buildUiStateFromHandle()
    }

    private fun buildUiStateFromHandle(): VisitFormUiState {
        val title = savedStateHandle.get<String>(KEY_TITLE).orEmpty()
        val phone = savedStateHandle.get<String>(KEY_PHONE).orEmpty()
        val dateIso = savedStateHandle.get<String>(KEY_DATE_ISO).orEmpty()
        val parsedDate = parseDateIso(dateIso)
        val hour = (savedStateHandle.get<Int>(KEY_HOUR) ?: DEFAULT_VISIT_HOUR).coerceIn(0, 23)
        val minute = (savedStateHandle.get<Int>(KEY_MINUTE) ?: DEFAULT_VISIT_MINUTE).coerceIn(0, 59)
        val notes = savedStateHandle.get<String>(KEY_NOTES).orEmpty()
        val statusName = savedStateHandle.get<String>(KEY_STATUS)
        val status = VisitStatus.entries.firstOrNull { it.name == statusName }
            ?: VisitStatus.PENDIENTE
        val isTargetMissing = savedStateHandle.get<Boolean>(KEY_TARGET_MISSING) == true

        val titleTouched = savedStateHandle.get<Boolean>(KEY_TITLE_TOUCHED) == true
        val phoneTouched = savedStateHandle.get<Boolean>(KEY_PHONE_TOUCHED) == true
        val dateTouched = savedStateHandle.get<Boolean>(KEY_DATE_TOUCHED) == true

        val rawTitleError = validateTitle(title)
        val rawPhoneError = validatePhone(phone)
        val rawDateError = validateDate(parsedDate)

        return VisitFormUiState(
            isEditing = editingVisitId != null,
            title = title,
            phone = phone,
            dateDisplay = parsedDate?.let(::formatDisplayDate).orEmpty(),
            selectedDateUtcMillis = parsedDate?.let(::localDateToUtcMillis),
            selectedHour = hour,
            selectedMinute = minute,
            timeDisplay = formatDisplayTime(hour, minute),
            notes = notes,
            status = status,
            titleError = if (titleTouched) rawTitleError else null,
            phoneError = if (phoneTouched) rawPhoneError else null,
            dateError = if (dateTouched) rawDateError else null,
            isFormValid = !isTargetMissing &&
                rawTitleError == null &&
                rawPhoneError == null &&
                rawDateError == null,
            isTargetMissing = isTargetMissing,
        )
    }

    private fun parseDateIso(dateIso: String): LocalDate? {
        if (dateIso.isBlank()) return null
        return runCatching { LocalDate.parse(dateIso) }.getOrNull()
    }

    private fun validateTitle(title: String): String? =
        if (title.trim().length < 3) {
            "Ingresá un título o nombre (mín. 3 caracteres)"
        } else {
            null
        }

    private fun validatePhone(phone: String): String? {
        val digitsCount = phone.count { it in '0'..'9' }
        return if (digitsCount !in 8..15) {
            "Ingresá un teléfono válido (8 a 15 dígitos)"
        } else {
            null
        }
    }

    private fun validateDate(selectedDate: LocalDate?): String? =
        if (selectedDate == null) {
            "Seleccioná una fecha en el calendario"
        } else {
            null
        }

    companion object {
        private const val KEY_INITIALIZED = "form_initialized"
        private const val KEY_TARGET_MISSING = "form_target_missing"
        private const val KEY_TITLE = "form_title"
        private const val KEY_PHONE = "form_phone"
        private const val KEY_DATE_ISO = "form_date_iso"
        private const val KEY_HOUR = "form_hour"
        private const val KEY_MINUTE = "form_minute"
        private const val KEY_NOTES = "form_notes"
        private const val KEY_STATUS = "form_status"
        private const val KEY_TITLE_TOUCHED = "form_title_touched"
        private const val KEY_PHONE_TOUCHED = "form_phone_touched"
        private const val KEY_DATE_TOUCHED = "form_date_touched"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as VisitasExpressApplication
                val handle = createSavedStateHandle()
                VisitFormViewModel(
                    savedStateHandle = handle,
                    repository = app.visitRepository,
                    editingVisitId = handle.toRoute<VisitFormDestination>().visitId,
                )
            }
        }
    }
}

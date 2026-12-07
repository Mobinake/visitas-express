package com.tufdora.visitasexpress.ui.form

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tufdora.visitasexpress.model.VisitStatus
import com.tufdora.visitasexpress.ui.theme.VisitasExpressTheme
import com.tufdora.visitasexpress.util.localDateToUtcMillis
import java.time.LocalDate

/**
 * Conector stateful que enlaza [VisitFormViewModel] con [VisitFormScreen].
 */
@Composable
fun VisitFormRoute(
    onBackClick: () -> Unit,
    onSaveSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VisitFormViewModel = viewModel(factory = VisitFormViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    VisitFormScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onTitleChange = viewModel::onTitleChange,
        onPhoneChange = viewModel::onPhoneChange,
        onDateSelected = viewModel::onDateSelected,
        onDatePickerDismissed = viewModel::onDatePickerDismissed,
        onTimeSelected = viewModel::onTimeSelected,
        onNotesChange = viewModel::onNotesChange,
        onStatusChange = viewModel::onStatusChange,
        onSaveClick = {
            if (viewModel.onSaveClick()) {
                onSaveSuccess()
            }
        },
        modifier = modifier,
    )
}

/**
 * Pantalla stateless de formulario reutilizable para alta y edición de visitas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitFormScreen(
    uiState: VisitFormUiState,
    onBackClick: () -> Unit,
    onTitleChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onDateSelected: (Long) -> Unit,
    onDatePickerDismissed: () -> Unit,
    onTimeSelected: (Int, Int) -> Unit,
    onNotesChange: (String) -> Unit,
    onStatusChange: (VisitStatus) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(text = if (uiState.isEditing) "Editar visita" else "Nueva visita")
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (uiState.isTargetMissing) {
            MissingEditTargetContent(
                onBackClick = onBackClick,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding),
            )
        } else {
            VisitFormContent(
                uiState = uiState,
                onTitleChange = onTitleChange,
                onPhoneChange = onPhoneChange,
                onOpenDatePicker = { showDatePicker = true },
                onOpenTimePicker = { showTimePicker = true },
                onNotesChange = onNotesChange,
                onStatusChange = onStatusChange,
                onSaveClick = onSaveClick,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .imePadding(),
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.selectedDateUtcMillis,
        )
        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
                onDatePickerDismissed()
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let(onDateSelected)
                        showDatePicker = false
                    },
                    enabled = datePickerState.selectedDateMillis != null,
                ) {
                    Text(text = "Aceptar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                        onDatePickerDismissed()
                    },
                ) {
                    Text(text = "Cancelar")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = uiState.selectedHour,
            initialMinute = uiState.selectedMinute,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(text = "Seleccionar hora") },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center,
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onTimeSelected(timePickerState.hour, timePickerState.minute)
                        showTimePicker = false
                    },
                ) {
                    Text(text = "Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(text = "Cancelar")
                }
            },
        )
    }
}

@Composable
private fun VisitFormContent(
    uiState: VisitFormUiState,
    onTitleChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onOpenDatePicker: () -> Unit,
    onOpenTimePicker: () -> Unit,
    onNotesChange: (String) -> Unit,
    onStatusChange: (VisitStatus) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = uiState.title,
            onValueChange = onTitleChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Título o contacto *") },
            placeholder = { Text(text = "Ej. Revisión técnica — Ana López") },
            singleLine = true,
            isError = uiState.titleError != null,
            supportingText = uiState.titleError?.let { error -> { Text(text = error) } },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
        )

        OutlinedTextField(
            value = uiState.phone,
            onValueChange = onPhoneChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Teléfono *") },
            placeholder = { Text(text = "+5491155551234") },
            singleLine = true,
            isError = uiState.phoneError != null,
            supportingText = {
                Text(
                    text = uiState.phoneError ?: "Incluye código de país para WhatsApp (ej. +54911...)",
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next,
            ),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PickerTextField(
                value = uiState.dateDisplay,
                label = "Fecha *",
                placeholder = "Elegir fecha",
                onClick = onOpenDatePicker,
                modifier = Modifier.weight(1.4f),
                isError = uiState.dateError != null,
                errorText = uiState.dateError,
                trailingIcon = {
                    IconButton(onClick = onOpenDatePicker) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = "Abrir calendario",
                        )
                    }
                },
            )

            PickerTextField(
                value = uiState.timeDisplay,
                label = "Hora",
                placeholder = "10:00",
                onClick = onOpenTimePicker,
                modifier = Modifier.weight(1f),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Estado",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VisitStatus.entries.forEach { statusOption ->
                    val isSelected = uiState.status == statusOption
                    val label = when (statusOption) {
                        VisitStatus.PENDIENTE -> "Pendiente"
                        VisitStatus.COMPLETADA -> "Completada"
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { onStatusChange(statusOption) },
                        label = { Text(text = label) },
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        } else {
                            null
                        },
                    )
                }
            }
        }

        OutlinedTextField(
            value = uiState.notes,
            onValueChange = onNotesChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(text = "Notas (opcional)") },
            placeholder = { Text(text = "Detalles útiles para la visita") },
            minLines = 3,
            maxLines = 5,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Default,
            ),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSaveClick,
            enabled = uiState.isFormValid,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = if (uiState.isEditing) "Guardar cambios" else "Guardar visita")
        }
    }
}

@Composable
private fun PickerTextField(
    value: String,
    label: String,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val currentOnClick by rememberUpdatedState(onClick)

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Release) {
                currentOnClick()
            }
        }
    }

    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        singleLine = true,
        interactionSource = interactionSource,
        modifier = modifier.semantics {
            onClick(label = label) {
                currentOnClick()
                true
            }
        },
        label = { Text(text = label) },
        placeholder = { Text(text = placeholder) },
        isError = isError,
        supportingText = errorText?.let { error -> { Text(text = error) } },
        trailingIcon = trailingIcon,
    )
}

@Composable
private fun MissingEditTargetContent(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "No encontramos la visita que intentás editar.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBackClick) {
                Text(text = "Volver")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VisitFormScreenCreatePreview() {
    VisitasExpressTheme {
        VisitFormScreen(
            uiState = VisitFormUiState(
                dateDisplay = "07/12/2026",
                selectedDateUtcMillis = localDateToUtcMillis(LocalDate.of(2026, 12, 7)),
            ),
            onBackClick = {},
            onTitleChange = {},
            onPhoneChange = {},
            onDateSelected = {},
            onDatePickerDismissed = {},
            onTimeSelected = { _, _ -> },
            onNotesChange = {},
            onStatusChange = {},
            onSaveClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VisitFormScreenEditPreview() {
    VisitasExpressTheme {
        VisitFormScreen(
            uiState = VisitFormUiState(
                isEditing = true,
                title = "Revisión de caldera — Carlos Méndez",
                phone = "+5491145821034",
                dateDisplay = "07/12/2026",
                selectedDateUtcMillis = localDateToUtcMillis(LocalDate.of(2026, 12, 7)),
                selectedHour = 16,
                selectedMinute = 30,
                timeDisplay = "16:30",
                notes = "Llevar manómetro.",
                status = VisitStatus.PENDIENTE,
                isFormValid = true,
            ),
            onBackClick = {},
            onTitleChange = {},
            onPhoneChange = {},
            onDateSelected = {},
            onDatePickerDismissed = {},
            onTimeSelected = { _, _ -> },
            onNotesChange = {},
            onStatusChange = {},
            onSaveClick = {},
        )
    }
}

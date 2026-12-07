package com.tufdora.visitasexpress.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tufdora.visitasexpress.data.SeedVisits
import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitStatus
import com.tufdora.visitasexpress.ui.theme.VisitasExpressTheme
import com.tufdora.visitasexpress.util.IntentLaunchResult
import com.tufdora.visitasexpress.util.openWhatsAppReminder
import com.tufdora.visitasexpress.util.shareVisitSummary
import kotlinx.coroutines.launch

/**
 * Conector stateful del detalle que observa [VisitDetailViewModel] y dispara los Intents nativos.
 */
@Composable
fun VisitDetailRoute(
    onBackClick: () -> Unit,
    onEditClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VisitDetailViewModel = viewModel(factory = VisitDetailViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    VisitDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onEditClick = {
            val visitId = (uiState as? VisitDetailUiState.Found)?.visit?.id
            if (visitId != null) {
                onEditClick(visitId)
            }
        },
        onToggleStatus = viewModel::onToggleStatus,
        onSendWhatsAppClick = { visit ->
            when (openWhatsAppReminder(context, visit)) {
                IntentLaunchResult.LAUNCHED -> Unit
                IntentLaunchResult.INVALID_PHONE ->
                    showMessage("El teléfono no es válido para abrir WhatsApp")
                IntentLaunchResult.NO_APP_FOUND ->
                    showMessage("No hay una app compatible para abrir el enlace de WhatsApp")
            }
        },
        onShareSummaryClick = { visit ->
            if (!shareVisitSummary(context, visit)) {
                showMessage("No se encontró ninguna app para compartir")
            }
        },
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

/**
 * Pantalla stateless de detalle de visita con State Hoisting, acciones rápidas y botón Atrás.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitDetailScreen(
    uiState: VisitDetailUiState,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onToggleStatus: () -> Unit,
    onSendWhatsAppClick: (Visit) -> Unit,
    onShareSummaryClick: (Visit) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Detalle de visita") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                        )
                    }
                },
                actions = {
                    if (uiState is VisitDetailUiState.Found) {
                        IconButton(onClick = onEditClick) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar visita",
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        when (uiState) {
            is VisitDetailUiState.Found -> {
                VisitDetailContent(
                    visit = uiState.visit,
                    onToggleStatus = onToggleStatus,
                    onSendWhatsAppClick = { onSendWhatsAppClick(uiState.visit) },
                    onShareSummaryClick = { onShareSummaryClick(uiState.visit) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding),
                )
            }

            VisitDetailUiState.NotFound -> {
                VisitNotFoundContent(
                    onBackClick = onBackClick,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding),
                )
            }
        }
    }
}

@Composable
private fun VisitDetailContent(
    visit: Visit,
    onToggleStatus: () -> Unit,
    onSendWhatsAppClick: () -> Unit,
    onShareSummaryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCompleted = visit.status == VisitStatus.COMPLETADA

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = visit.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )

                FilterChip(
                    selected = isCompleted,
                    onClick = onToggleStatus,
                    label = {
                        Text(
                            text = if (isCompleted) "Completada (tocar para reabrir)" else "Pendiente (tocar para completar)",
                        )
                    },
                    leadingIcon = if (isCompleted) {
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

                HorizontalDivider()

                DetailField(label = "Fecha y hora", value = visit.scheduledAt)
                DetailField(label = "Teléfono", value = visit.phone)
                DetailField(
                    label = "Notas",
                    value = visit.notes.ifBlank { "Sin notas adicionales" },
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onSendWhatsAppClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Enviar recordatorio por WhatsApp")
            }

            OutlinedButton(
                onClick = onShareSummaryClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Compartir resumen")
            }
        }
    }
}

@Composable
private fun DetailField(
    label: String,
    value: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

@Composable
private fun VisitNotFoundContent(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "No encontramos esta visita. Puede haberse eliminado o cerrado.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBackClick) {
                Text(text = "Volver al listado")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VisitDetailScreenFoundPreview() {
    VisitasExpressTheme {
        VisitDetailScreen(
            uiState = VisitDetailUiState.Found(SeedVisits.first()),
            onBackClick = {},
            onEditClick = {},
            onToggleStatus = {},
            onSendWhatsAppClick = {},
            onShareSummaryClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VisitDetailScreenNotFoundPreview() {
    VisitasExpressTheme {
        VisitDetailScreen(
            uiState = VisitDetailUiState.NotFound,
            onBackClick = {},
            onEditClick = {},
            onToggleStatus = {},
            onSendWhatsAppClick = {},
            onShareSummaryClick = {},
        )
    }
}

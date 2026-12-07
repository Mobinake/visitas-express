package com.tufdora.visitasexpress.ui.visits

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tufdora.visitasexpress.data.SeedVisits
import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitFilter
import com.tufdora.visitasexpress.model.VisitStatus
import com.tufdora.visitasexpress.ui.theme.VisitasExpressTheme

/**
 * Conector stateful que enlaza [VisitsListViewModel] con [VisitsListScreen].
 */
@Composable
fun VisitsListRoute(
    onVisitClick: (String) -> Unit,
    onAddVisitClick: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    viewModel: VisitsListViewModel = viewModel(factory = VisitsListViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    VisitsListScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onFilterSelected = viewModel::onFilterSelected,
        onToggleVisitStatus = viewModel::onToggleVisitStatus,
        onVisitClick = onVisitClick,
        onAddVisitClick = onAddVisitClick,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

/**
 * Pantalla stateless de listado de visitas con buscador, chips de estado y botón flotante.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitsListScreen(
    uiState: VisitsListUiState,
    onQueryChange: (String) -> Unit,
    onFilterSelected: (VisitFilter) -> Unit,
    onToggleVisitStatus: (String) -> Unit,
    onVisitClick: (String) -> Unit,
    onAddVisitClick: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = "Visitas Express")
                        Text(
                            text = "${uiState.visits.size} de ${uiState.totalCount} visitas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddVisitClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Nueva visita",
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding(),
        ) {
            SearchAndFilterBar(
                query = uiState.query,
                selectedFilter = uiState.selectedFilter,
                onQueryChange = onQueryChange,
                onFilterSelected = onFilterSelected,
            )

            if (uiState.visits.isEmpty()) {
                val hasActiveFilters = uiState.query.isNotBlank() ||
                    uiState.selectedFilter != VisitFilter.TODAS
                EmptyVisitsState(
                    hasActiveFilters = hasActiveFilters,
                    onClearFilters = {
                        onQueryChange("")
                        onFilterSelected(VisitFilter.TODAS)
                    },
                    modifier = Modifier.weight(1f),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 88.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(
                        items = uiState.visits,
                        key = { visit -> visit.id },
                    ) { visit ->
                        VisitCard(
                            visit = visit,
                            onClick = { onVisitClick(visit.id) },
                            onToggleStatus = { onToggleVisitStatus(visit.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchAndFilterBar(
    query: String,
    selectedFilter: VisitFilter,
    onQueryChange: (String) -> Unit,
    onFilterSelected: (VisitFilter) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text(text = "Buscar por nombre, teléfono o nota") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = null,
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Limpiar búsqueda",
                        )
                    }
                }
            },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            VisitFilter.entries.forEach { filter ->
                val isSelected = filter == selectedFilter
                FilterChip(
                    selected = isSelected,
                    onClick = { onFilterSelected(filter) },
                    label = { Text(text = filter.label) },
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
}

@Composable
private fun VisitCard(
    visit: Visit,
    onClick: () -> Unit,
    onToggleStatus: () -> Unit,
) {
    val isCompleted = visit.status == VisitStatus.COMPLETADA

    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = visit.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )

                FilterChip(
                    selected = isCompleted,
                    onClick = onToggleStatus,
                    label = {
                        Text(
                            text = if (isCompleted) "Completada" else "Pendiente",
                        )
                    },
                    leadingIcon = if (isCompleted) {
                        {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else {
                        null
                    },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = visit.scheduledAt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = visit.phone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (visit.notes.isNotBlank()) {
                Text(
                    text = visit.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun EmptyVisitsState(
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (hasActiveFilters) {
                    "No hay visitas que coincidan con tu búsqueda o filtro."
                } else {
                    "Todavía no hay visitas cargadas."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (hasActiveFilters) {
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onClearFilters) {
                    Text(text = "Limpiar filtros")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VisitsListScreenPreview() {
    VisitasExpressTheme {
        VisitsListScreen(
            uiState = VisitsListUiState(
                visits = SeedVisits,
                totalCount = SeedVisits.size,
            ),
            onQueryChange = {},
            onFilterSelected = {},
            onToggleVisitStatus = {},
            onVisitClick = {},
            onAddVisitClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun VisitsListScreenEmptyPreview() {
    VisitasExpressTheme {
        VisitsListScreen(
            uiState = VisitsListUiState(
                query = "inexistente",
                selectedFilter = VisitFilter.PENDIENTES,
                visits = emptyList(),
                totalCount = SeedVisits.size,
            ),
            onQueryChange = {},
            onFilterSelected = {},
            onToggleVisitStatus = {},
            onVisitClick = {},
            onAddVisitClick = {},
        )
    }
}

package com.tufdora.visitasexpress.data

import com.tufdora.visitasexpress.model.VisitFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Fake en memoria de [UserPreferencesRepository] para pruebas unitarias sin disco ni Context.
 */
class FakeUserPreferencesRepository(
    initialFilter: VisitFilter = VisitFilter.TODAS,
) : UserPreferencesRepository {

    private val _selectedFilter = MutableStateFlow(initialFilter)
    override val selectedFilter: Flow<VisitFilter> = _selectedFilter.asStateFlow()

    override suspend fun setSelectedFilter(filter: VisitFilter) {
        _selectedFilter.value = filter
    }
}

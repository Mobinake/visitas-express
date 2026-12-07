package com.tufdora.visitasexpress.data

import com.tufdora.visitasexpress.model.Visit
import com.tufdora.visitasexpress.model.VisitStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemoryVisitRepositoryTest {

    private val first = Visit(
        id = "v1",
        title = "Visita 1",
        phone = "+5491111111111",
        scheduledAt = "07/12/2026 10:00",
        status = VisitStatus.PENDIENTE,
    )
    private val second = Visit(
        id = "v2",
        title = "Visita 2",
        phone = "+5491122222222",
        scheduledAt = "08/12/2026 11:00",
        status = VisitStatus.COMPLETADA,
    )

    @Test
    fun saveVisit_prependsNewVisitAndReplacesExistingInPlace() {
        val repository = InMemoryVisitRepository(listOf(first, second))
        val newVisit = first.copy(id = "v3", title = "Nueva")

        repository.saveVisit(newVisit)
        assertEquals(listOf("v3", "v1", "v2"), repository.visits.value.map { it.id })

        val updatedSecond = second.copy(title = "Visita 2 Editada")
        repository.saveVisit(updatedSecond)
        assertEquals(listOf("v3", "v1", "v2"), repository.visits.value.map { it.id })
        assertEquals("Visita 2 Editada", repository.getVisitById("v2")?.title)
    }

    @Test
    fun toggleStatus_switchesBothDirections() {
        val repository = InMemoryVisitRepository(listOf(first, second))

        repository.toggleStatus("v1")
        repository.toggleStatus("v2")

        assertEquals(VisitStatus.COMPLETADA, repository.getVisitById("v1")?.status)
        assertEquals(VisitStatus.PENDIENTE, repository.getVisitById("v2")?.status)
    }

    @Test
    fun deleteVisit_removesTarget() {
        val repository = InMemoryVisitRepository(listOf(first, second))

        repository.deleteVisit("v1")

        assertNull(repository.getVisitById("v1"))
        assertEquals(listOf("v2"), repository.visits.value.map { it.id })
    }
}

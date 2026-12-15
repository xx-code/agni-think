package domain.entities

import domain.exceptions.ValidationException
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

class SpendingPeriod(
    id: UUID = UUID.randomUUID(),
    val userId: UUID,
    spendingPeriodTemplateId: UUID,
    startDate: LocalDate,
    endDate: LocalDate,
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
): Entity(id, createdAt = createdAt, updatedAt = updatedAt) {
    var spendingPeriodTemplateId by cleanObservable(spendingPeriodTemplateId, this)
    var startDate: LocalDate by cleanObservable(startDate, this, {
        it < this.endDate
    }) {
        ValidationException.SpendingPeriodStartDateMustBeLesserThanEndDate(it, this.endDate)
    }
    var endDate: LocalDate by cleanObservable(endDate, this, {
        it > this.startDate
    }) {
        ValidationException.SpendingPeriodEndDateMustBeGreaterThanStartDate(this.startDate, it)
    }
}
package domain.entities

import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID


class FinanceReport(
    id: UUID = UUID.randomUUID(),
    val userId: UUID = UUID.randomUUID(),
    title: String,
    description: String,
    date: LocalDate = LocalDate.now(),
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
): Entity(id, createdAt = createdAt, updatedAt = updatedAt) {
    var title by cleanObservable(title, this)
    var description by cleanObservable(description, this)
    var date by cleanObservable(date, this)
}
package domain.entities

import domain.enums.DeductionBaseType
import domain.enums.DeductionModeType
import java.time.LocalDateTime
import java.util.UUID


class Deduction(
    id: UUID = UUID.randomUUID(),
    val userId: UUID,
    title: String,
    val base: DeductionBaseType,
    val mode: DeductionModeType,
    description: String,
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
): Entity(id = id, createdAt = createdAt, updatedAt = updatedAt) {
    var title: String by cleanObservable(title, this)
    var description: String by cleanObservable(description, this)
}
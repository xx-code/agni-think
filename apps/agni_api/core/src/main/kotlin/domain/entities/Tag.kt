package domain.entities

import java.time.LocalDateTime
import java.util.UUID

class Tag(
    id: UUID = UUID.randomUUID(),
    value: String,
    color: Color,
    val userId: UUID? = null,
    isSystem: Boolean = false,
    isArchived: Boolean = false,
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
) : Entity(id = id, createdAt = createdAt, updatedAt = updatedAt) {

    var value by cleanObservable(value, this)

    var color by cleanObservable(color, this)

    var isSystem by cleanObservable(isSystem, this)

    var isArchived by cleanObservable(isArchived, this)
}
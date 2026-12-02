package domain.entities

import java.time.LocalDateTime
import java.util.UUID


class Category(
    id: UUID = UUID.randomUUID(),
    title: String,
    icon: String,
    color: Color,
    val userId: UUID? = null,
    isSystem: Boolean = false,
    isArchived: Boolean = false,
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
): Entity(id = id, createdAt = createdAt, updatedAt = updatedAt) {
    var title: String by cleanObservable(title, this)

    var icon: String by cleanObservable(icon, this)

    var color: Color by cleanObservable(color, this)

    var isSystem: Boolean by cleanObservable(isSystem, this)

    var isArchived: Boolean by cleanObservable(isArchived, this)
}
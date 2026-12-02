package domain.entities

import java.time.LocalDateTime
import java.util.UUID


class Notification(
    id: UUID = UUID.randomUUID(),
    val userId: UUID,
    val title: String,
    val content: String,
    val dateTime: LocalDateTime = LocalDateTime.now(),
    isRead: Boolean = false,
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
): Entity(id = id, createdAt = createdAt, updatedAt = updatedAt) {
    var isRead by cleanObservable(isRead, this)

    companion object {
        val SYSTEM_USER_ID: UUID = UUID(0L, 0L)
    }
}
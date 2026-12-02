package domain.entities

import java.time.LocalDateTime
import java.util.UUID

class User(
    id: UUID = UUID.randomUUID(),
    val externalUserId: String,
    username: String,
    email: Email,
    apiToken: String,
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
): Entity(id, createdAt = createdAt, updatedAt = updatedAt) {
    var username by cleanObservable(username, this)
    var email by cleanObservable(email, this)
    var apiToken by cleanObservable(apiToken, this)
}
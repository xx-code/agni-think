package domain.entities

import java.time.LocalDateTime
import java.util.UUID

class AuditLog(
    id: UUID = UUID.randomUUID(),
    val module: String,
    val description: String,
    val userId: UUID,
    val action: String,
    val performAt: LocalDateTime
): Entity(id)

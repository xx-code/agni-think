package domain.entities

import domain.enums.AuditLogActionType
import java.time.LocalDateTime
import java.util.UUID

class AuditLog(
    id: UUID = UUID.randomUUID(),
    val module: String,
    val description: String,
    val userId: UUID,
    val action: AuditLogActionType,
    val success: Boolean = true,
    val performAt: LocalDateTime = LocalDateTime.now(),
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
): Entity(id, createdAt, updatedAt)

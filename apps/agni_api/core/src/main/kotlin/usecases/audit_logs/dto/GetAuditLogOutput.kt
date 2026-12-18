package usecases.audit_logs.dto

import java.time.LocalDateTime
import java.util.UUID

data class GetAuditLogOutput(
    val id: UUID,
    val module: String,
    val description: String,
    val userId: UUID,
    val action: String,
    val success: Boolean,
    val performAt: LocalDateTime
)

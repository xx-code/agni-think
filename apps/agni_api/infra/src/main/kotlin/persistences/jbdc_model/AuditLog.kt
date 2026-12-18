package persistences.jbdc_model

import domain.entities.AuditLog
import domain.enums.AuditLogActionType
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDateTime
import java.util.UUID

@Table("audit_logs")
data class JdbcAuditLogModel(
    @Id
    @get:JvmName("getIdentifier")
    val auditLogId: UUID,
    val userId: UUID,
    val description: String,
    val module: String,
    val success: Boolean,
    val action: String,
    val performAt: LocalDateTime,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime

) : JdbcModel() {
    override fun getId(): UUID {
        return auditLogId
    }
}

@Component
class JdbcAuditLogModelMapper(): IMapper<JdbcAuditLogModel, AuditLog> {
    override fun toDomain(model: JdbcAuditLogModel): AuditLog {
        return AuditLog(
            id = model.id,
            userId = model.userId,
            description = model.description,
            success = model.success,
            module = model.module,
            action = AuditLogActionType.fromString(model.action),
            performAt = model.performAt,
            createdAt = model.createdAt,
            updatedAt = model.updatedAt,
        )
    }

    override fun toModel(entity: AuditLog): JdbcAuditLogModel {

        return JdbcAuditLogModel(
            auditLogId = entity.id,
            userId = entity.userId,
            description = entity.description,
            module = entity.module,
            success = entity.success,
            action = entity.action.value,
            performAt = entity.performAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "audit_log_id",
        "userId" to "user_id",
        "description" to "description",
        "module" to "module",
        "success" to "success",
        "action" to "action",
        "performAt" to "perform_at",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "audit_logs"

    override fun getSortField(): Set<String> {
        return setOf("module", "action", "success", "performAt")
    }

    override fun getModelClass(): Class<JdbcAuditLogModel> = JdbcAuditLogModel::class.java
}
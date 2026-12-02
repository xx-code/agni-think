package persistences.jbdc_model

import domain.entities.AgentSuggestion
import domain.enums.AgentSuggestionStatusType
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDateTime
import java.util.UUID

@Table("agent_suggestions")
data class JdbcAgentSuggestionModel(
    @Id
    @get:JvmName("getIdentifier")
    val agentSuggestionId: UUID,
    val userId: UUID,
    @Column("agent_id")
    val agentId: String,
    @Column("agent_name")
    val agentName: String,
    val title: String,
    val description: String,
    @Column("confidence_score")
    val confidenceScore: Double,
    val status: String,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return agentSuggestionId
    }
}

@Component
class JdbcAgentSuggestionModelMapper: IMapper<JdbcAgentSuggestionModel, AgentSuggestion> {
    override fun toDomain(model: JdbcAgentSuggestionModel): AgentSuggestion {
        return AgentSuggestion(
            id = model.id,
            agentId = model.agentId,
            agentName = model.agentName,
            title = model.title,
            description = model.description,
            confidenceScore = model.confidenceScore,
            userId = model.userId,
            status = AgentSuggestionStatusType.fromString(model.status),
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: AgentSuggestion): JdbcAgentSuggestionModel {
        return JdbcAgentSuggestionModel(
            agentSuggestionId = entity.id,
            title = entity.title,
            agentId = entity.agentId,
            agentName = entity.agentName,
            description = entity.description,
            confidenceScore = entity.confidenceScore,
            userId = entity.userId,
            status = entity.status.toString(),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "agent_suggestion_id",
        "userId" to "user_id",
        "agentId" to "agent_id",
        "agentName" to "agent_name",
        "title" to "title",
        "description" to "description",
        "confidenceScore" to "confidence_score",
        "status" to "status",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "agent_suggestions"

    override fun getSortField(): Set<String> {
        return setOf("agentId", "agentName", "confidenceScore", "status", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcAgentSuggestionModel> = JdbcAgentSuggestionModel::class.java
}
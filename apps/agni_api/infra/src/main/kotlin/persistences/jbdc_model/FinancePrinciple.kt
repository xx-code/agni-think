package persistences.jbdc_model

import domain.entities.FinancePrinciple
import domain.enums.PrincipleType
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDateTime
import java.util.UUID

@Table("finance_principles")
data class JdbcFinancePrincipleModel(
    @Id
    @get:JvmName("getIdentifier")
    val financePrincipleId: UUID,
    val userId: UUID,

    val name: String,
    val description: String,
    val targetType: String,
    val strictness: Int,
    val logicRules: String?,


    @Column("created_at")

    val createdAt: LocalDateTime,

    @Column("updated_at")

    val updatedAt: LocalDateTime

) : JdbcModel() {
    override fun getId(): UUID {
        return financePrincipleId
    }
}

@Component
class JdbcFinancePrincipleMapper: IMapper<JdbcFinancePrincipleModel, FinancePrinciple> {
    override fun toDomain(model: JdbcFinancePrincipleModel): FinancePrinciple {
        return FinancePrinciple(
            id = model.id,
            name = model.name,
            userId = model.userId,
            description = model.description,
            strictness = model.strictness,
            targetType = PrincipleType.fromString(model.targetType),
            logicRules = model.logicRules,
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: FinancePrinciple): JdbcFinancePrincipleModel {
        return JdbcFinancePrincipleModel(
            financePrincipleId = entity.id,
            userId = entity.userId,
            name = entity.name,
            description = entity.description,
            strictness = entity.strictness,
            targetType = entity.targetType.value,
            logicRules = entity.logicRules,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "finance_principle_id",
        "userId" to "user_id",
        "name" to "name",
        "description" to "description",
        "targetType" to "target_type",
        "strictness" to "strictness",
        "logicRules" to "logic_rules",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "finance_principles"

    override fun getSortField(): Set<String> {
        return setOf("createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcFinancePrincipleModel> = JdbcFinancePrincipleModel::class.java
}
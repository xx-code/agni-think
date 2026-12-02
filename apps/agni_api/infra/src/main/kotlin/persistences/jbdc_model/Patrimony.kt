package persistences.jbdc_model

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import domain.entities.Patrimony
import domain.enums.PatrimonyType
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDateTime
import java.util.UUID

@Table("patrimonies")
data class JdbcPatrimonyModel(
    @Id
    @get:JvmName("getIdentifier")
    val patrimonyId: UUID,
    val userId: UUID,

    val title: String,

    val type: String,
    val amount: Double,

    @Column("account_ids")
    val accountIds: String,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return patrimonyId
    }
}

@Component
class JdbcPatrimonyModelMapper(
    private val objectMapper: ObjectMapper
): IMapper<JdbcPatrimonyModel, Patrimony> {
    override fun toDomain(model: JdbcPatrimonyModel): Patrimony {
        val accountIds = objectMapper.readValue<List<String>>(model.accountIds)
            .map { UUID.fromString(it) }
            .toSet()

        return Patrimony(
            id = model.id,
            userId = model.userId,
            title = model.title,
            amount = model.amount,
            accountIds = accountIds.toMutableSet(),
            type = PatrimonyType.fromString(model.type),
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: Patrimony): JdbcPatrimonyModel {
        return JdbcPatrimonyModel(
            patrimonyId = entity.id,
            userId = entity.userId,
            title = entity.title,
            amount = entity.amount,
            accountIds = objectMapper.writeValueAsString(entity.accountIds.map { it.toString() }),
            type = entity.type.value,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "patrimony_id",
        "userId" to "user_id",
        "title" to "title",
        "type" to "type",
        "amount" to "amount",
        "accountIds" to "jsonb_scalar_array:account_ids",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "patrimonies"

    override fun getSortField(): Set<String> {
        return setOf("createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcPatrimonyModel> = JdbcPatrimonyModel::class.java
}

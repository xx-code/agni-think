package persistences.jbdc_model

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import domain.entities.Transaction
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDateTime
import java.util.UUID

@Table("transactions")
data class JdbcTransactionModel(
    @Id
    @get:JvmName("getIdentifier")
    val transactionId: UUID,

    val invoiceId: UUID,

    val moneyAmount: Double,

    @Column("category_id")
    val categoryId: UUID,

    val description: String,

    @Column("tag_ids")
    val tagIds: String,

    @Column("budget_ids")
    val budgetIds: String,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return transactionId
    }
}

@Component
class JdbcTransactionModelMapper(
    private val objectMapper: ObjectMapper
): IMapper<JdbcTransactionModel, Transaction> {
    private fun parseUuidSet(json: String?): Set<UUID> {
        if (json.isNullOrBlank()) return emptySet()

        return runCatching {
            // Lecture du tableau JSON sous forme de List<String>
            objectMapper.readValue<List<String>>(json)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { UUID.fromString(it) }
                .toSet()
        }.getOrElse {
            // Sécurité de secours au cas où la BDD contient des formats mal formés ou entre crochet sans guillemets JSON
            json.trim('[', ']', ' ', '\n', '\r')
                .split(",")
                .map { it.replace("\"", "").trim() }
                .filter { it.isNotEmpty() }
                .map { UUID.fromString(it) }
                .toSet()
        }
    }

    override fun toDomain(model: JdbcTransactionModel): Transaction {
        val budgetIdsSet: Set<UUID> = parseUuidSet(model.budgetIds)
        val tagIdsSet: Set<UUID> = parseUuidSet(model.tagIds)

        return Transaction(
            id = model.transactionId,
            invoiceId = model.invoiceId,
            categoryId = model.categoryId,
            amount = model.moneyAmount,
            tagIds = tagIdsSet.toMutableSet(),
            budgetIds = budgetIdsSet.toMutableSet(),
            description = model.description,
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: Transaction): JdbcTransactionModel {
        return  JdbcTransactionModel(
            transactionId = entity.id,
            invoiceId = entity.invoiceId,
            moneyAmount = entity.amount,
            categoryId = entity.categoryId,
            description = entity.description,
            tagIds = objectMapper.writeValueAsString(entity.tagIds.map { it.toString() }) ,
            budgetIds = objectMapper.writeValueAsString(entity.budgetIds.map {it.toString()}),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "transaction_id",
        "invoiceId" to "invoice_id",
        "categoryId" to "category_id",
        "amount" to "money_amount",
        "tagIds" to "jsonb_scalar_array:tag_ids",
        "budgetIds" to "jsonb_scalar_array:budget_ids",
        "description" to "description",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "transactions"

    override fun getSortField(): Set<String> {
        return setOf("moneyAmount", "categoryId", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcTransactionModel> = JdbcTransactionModel::class.java
}

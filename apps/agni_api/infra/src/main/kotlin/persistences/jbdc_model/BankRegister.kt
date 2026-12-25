package persistences.jbdc_model

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import domain.entities.BankRegister
import domain.enums.BankRegisterStatusType
import domain.value_objects.AccountLinked
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDateTime
import java.util.UUID

@Table("bank_registers")
data class JdbcBankRegisterModel(
    @Id
    @get:JvmName("getIdentifier")
    val bankRegisterId: UUID,
    val userId: UUID,
    val institutionId: String,
    val accessCode: String,
    val title: String,
    val cursor: String,
    val status: String,
    @Column("accounts_linked")
    val accountsLinked: String,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return bankRegisterId
    }
}

@Component
class JdbcBankRegisterModelMapper(
    private val objectMapper: ObjectMapper
): IMapper<JdbcBankRegisterModel, BankRegister> {
    override fun toDomain(model: JdbcBankRegisterModel): BankRegister {
        val accountsLinkedJson: Set<Map<String, Any>> = objectMapper.readValue<List<Map<String, Any>>>(model.accountsLinked).toSet()

        return BankRegister(
            id = model.bankRegisterId,
            userId = model.userId,
            institutionId = model.institutionId,
            accessCode = model.accessCode,
            title = model.title,
            accountsLinked = accountsLinkedJson.map { AccountLinked.fromMap(it) }.toSet(),
            cursor = model.cursor,
            status = BankRegisterStatusType.fromString(model.status),
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: BankRegister): JdbcBankRegisterModel {
        return JdbcBankRegisterModel(
            bankRegisterId = entity.id,
            userId = entity.userId,
            title = entity.title,
            institutionId = entity.institutionId,
            accessCode = entity.accessCode,
            cursor = entity.cursor,
            status = entity.status.value,
            accountsLinked = objectMapper.writeValueAsString(entity.accountsLinked.map { it.toMap() }),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "bankRegisterId" to "bank_register_id",
        "userId" to "user_id",
        "institutionId" to "institution_id",
        "accessCode" to "access_code",
        "title" to "title",
        "cursor" to "cursor",
        "status" to "status",
        "accountsLinked" to "accounts_linked",
        "accountsLinked.accountId" to  "accounts_linked.accountId",
        "accountsLinked.bankAccountId" to "accounts_linked.bankAccountId",
        "accountsLinked.bankName" to "accounts_linked.bankName",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "bank_registers"

    override fun getSortField(): Set<String> {
        return setOf("status", "cursor", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcBankRegisterModel> = JdbcBankRegisterModel::class.java
}

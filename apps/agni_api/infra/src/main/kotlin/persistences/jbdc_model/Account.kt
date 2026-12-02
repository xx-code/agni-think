package persistences.jbdc_model

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import domain.entities.Account
import domain.entities.Color
import domain.enums.AccountType
import domain.interfaces.IAccountDetail
import domain.value_objects.BrokingAccountDetail
import domain.value_objects.BusinessAccountDetail
import domain.value_objects.CheckingAccountDetail
import domain.value_objects.CreditCardAccountDetail
import domain.value_objects.SavingAccountDetail
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDateTime
import java.util.UUID

@Table("accounts")
data class JbdcAccountModel(
    @Id
    @get:JvmName("getIdentifier")
    val accountId: UUID,
    val userId: UUID,
    val title: String,
    val balance: Double,
    val type: String,
    @Column("currency_id")
    val currencyId: UUID?,
    val detail: String?,
    val color: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime

) : JdbcModel() {
    override fun getId(): UUID {
        return accountId
    }
}

@Component
class JdbcAccountModelMapper(
    private val objectMapper: ObjectMapper
): IMapper<JbdcAccountModel, Account> {
    override fun toDomain(model: JbdcAccountModel): Account {
        var detail: IAccountDetail = CheckingAccountDetail(0.0)

        if (model.detail != null) {
            val detailMap = model.detail.let {
                objectMapper.readValue<Map<String, Any>?>(it)
            } ?: emptyMap()


            detail = when(AccountType.fromString(model.type)) {
                AccountType.SAVING -> SavingAccountDetail.fromMap(detailMap)
                AccountType.CREDIT_CARD-> CreditCardAccountDetail.fromMap(detailMap)
                AccountType.CHECKING -> CheckingAccountDetail.fromMap(detailMap)
                AccountType.BROKING-> BrokingAccountDetail.fromMap(detailMap)
                AccountType.BUSINESS -> BusinessAccountDetail(0.0)
            }
        }

        return Account(
            id = model.id,
            userId = model.userId,
            title = model.title,
            balance = model.balance,
            currencyId = model.currencyId,
            detail = detail,
            color = Color(model.color),
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: Account): JbdcAccountModel {
        val detailJson = objectMapper.writeValueAsString(entity.detail.toMap())

        return JbdcAccountModel(
            accountId = entity.id,
            userId = entity.userId,
            title = entity.title,
            type = entity.detail.getType().value,
            balance = entity.balance,
            currencyId = entity.currencyId,
            detail = detailJson,
            color = entity.color.toString(),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "account_id",
        "userId" to "user_id",
        "title" to "title",
        "type" to "type",
        "balance" to "balance",
        "currencyId" to "currency_id",
        "detail" to "detail",
        "color" to "color",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "accounts"

    override fun getSortField(): Set<String> {
        return setOf("title", "balance", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JbdcAccountModel> = JbdcAccountModel::class.java
}
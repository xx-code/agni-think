package persistences.jbdc_model

import domain.entities.IncomeSource
import domain.enums.IncomeSourceFrequencyType
import domain.enums.IncomeSourceType
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Table("income_sources")
data class JdbcIncomeSourceModel(
    @Id
    @get:JvmName("getIdentifier")
    val incomeSourceId: UUID,
    val userId: UUID,

    val name: String,
    val type: String,
    val payFrequency: String,
    val reliabilityLevel: Int,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val taxRate: Double,
    val otherRate: Double,
    val linkedAccountId: UUID?,
    val annualGrossAmount: Double?,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return incomeSourceId
    }
}

@Component
class JdbcIncomeSourceMapper: IMapper<JdbcIncomeSourceModel, IncomeSource> {
    override fun toDomain(model: JdbcIncomeSourceModel): IncomeSource {
        return IncomeSource(
            id = model.id,
            userId = model.userId,
            title = model.name,
            type = IncomeSourceType.fromString(model.type),
            payFrequency = IncomeSourceFrequencyType.fromString(model.payFrequency),
            reliabilityLevel = model.reliabilityLevel,
            startDate = model.startDate,
            taxRate = model.taxRate,
            otherRate = model.otherRate,
            linkedAccountId = model.linkedAccountId,
            annualGrossAmount = model.annualGrossAmount,
            endDate = model.endDate,
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: IncomeSource): JdbcIncomeSourceModel {
        return JdbcIncomeSourceModel(
            incomeSourceId = entity.id,
            userId = entity.userId,
            name = entity.title,
            type = entity.type.value,
            payFrequency = entity.payFrequency.value,
            reliabilityLevel = entity.reliabilityLevel,
            startDate = entity.startDate,
            taxRate = entity.taxRate,
            otherRate = entity.otherRate,
            linkedAccountId = entity.linkedAccountId,
            annualGrossAmount = entity.annualGrossAmount,
            endDate = entity.endDate,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "income_source_id",
        "userId" to "user_id",
        "title" to "name",
        "type" to "type",
        "payFrequency" to "pay_frequency",
        "reliabilityLevel" to "reliability_level",
        "startDate" to "start_date",
        "endDate" to "end_date",
        "taxRate" to "tax_rate",
        "otherRate" to "other_rate",
        "linkedAccountId" to "linked_account_id",
        "annualGrossAmount" to "annual_gross_amount",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "income_sources"

    override fun getSortField(): Set<String> {
        return setOf("startDate", "endDate", "taxRate", "otherRate", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcIncomeSourceModel> = JdbcIncomeSourceModel::class.java
}
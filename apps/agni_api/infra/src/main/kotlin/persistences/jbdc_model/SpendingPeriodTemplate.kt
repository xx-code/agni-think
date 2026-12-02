package persistences.jbdc_model

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import domain.entities.SpendingPeriodTemplate
import domain.value_objects.SchedulerRecurrence
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Table("spending_period_templates")
data class JdbcSpendingPeriodTemplateModel(
    @Id
    @get:JvmName("getIdentifier")
    val spendingPeriodTemplateId: UUID,
    val userId: UUID,
    @Column("is_active")
    val isActive: Boolean,
    @Column("start_date")
    val startDate: LocalDate,
    val recurrence: String,

    @Column("target_budget_ids")
    val targetBudgetIds: String,
    @Column("created_date")
    var createdDate: LocalDateTime,
    @Column("updated_date")
    var updatedDate: LocalDateTime,
    @Column("end_date")
    val endDate: LocalDate? = null,
) : JdbcModel() {
    override fun getId(): UUID {
        return spendingPeriodTemplateId
    }
}

@Component
class JdbcSpendingPeriodTemplateMapper(
    private val objectMapper: ObjectMapper
): IMapper<JdbcSpendingPeriodTemplateModel, SpendingPeriodTemplate> {
    override fun toDomain(model: JdbcSpendingPeriodTemplateModel): SpendingPeriodTemplate {
        val recurrenceJson = objectMapper.readValue<Map<String, Any>>(model.recurrence)

        val budgetIdsSet: Set<UUID> = model.targetBudgetIds?.let { json ->
            objectMapper.readValue<List<String>>(json)
                .map { UUID.fromString(it) }
                .toSet()
        } ?: emptySet()

        val entity = SpendingPeriodTemplate(
            id = model.spendingPeriodTemplateId,
            userId = model.userId,
            startDate = model.startDate,
            recurrence = SchedulerRecurrence.fromMap(recurrenceJson),
            isActive = model.isActive,
            targetBudgetIds = budgetIdsSet,
            endDate = model.endDate
        )
        entity.initDate(model.createdDate, model.updatedDate)

        return entity
    }

    override fun toModel(entity: SpendingPeriodTemplate): JdbcSpendingPeriodTemplateModel {
        return JdbcSpendingPeriodTemplateModel(
            spendingPeriodTemplateId = entity.id,
            isActive = entity.isActive,
            startDate = entity.startDate,
            recurrence = objectMapper.writeValueAsString(entity.recurrence.toMap()),
            createdDate = entity.createdAt,
            updatedDate = entity.updatedAt,
            targetBudgetIds = objectMapper.writeValueAsString(entity.targetBudgetIds.map { it.toString() }),
            userId = entity.userId,
            endDate = entity.endDate
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "spending_period_template_id",
        "userId" to "user_id",
        "isActive" to "is_active",
        "startDate" to "start_date",
        "recurrence.period" to "recurrence->>'period'",
        "recurrence.interval" to "recurrence->>'interval'",
        "createdDate" to "created_date",
        "createdAt" to "created_at",
        "updatedDate" to "updated_date",
        "updatedAt" to "updated_at",
        "endDate" to "end_date",
        "targetBudgetIds" to "jsonb_scalar_array:target_budget_ids"
    )

    override fun getTableName(): String = "spending_period_templates"

    override fun getSortField(): Set<String> {
        return setOf("startDate", "endDate", "createdDate", "updatedDate", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcSpendingPeriodTemplateModel> = JdbcSpendingPeriodTemplateModel::class.java
}

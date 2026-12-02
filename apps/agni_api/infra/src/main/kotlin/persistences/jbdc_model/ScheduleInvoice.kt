package persistences.jbdc_model

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import domain.entities.ScheduleInvoice
import domain.enums.InvoiceType
import domain.enums.ScheduleInvoiceType
import domain.value_objects.ScheduleInvoiceModuleLinker
import domain.value_objects.Scheduler
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDateTime
import java.util.UUID

@Table("schedule_transactions")
data class JdbcScheduleInvoiceModel(
    @Id
    @get:JvmName("getIdentifier")
    val scheduleTransactionId: UUID,
    val userId: UUID,

    @Column("account_id")
    val accountId: UUID,

    @Column("category_id")
    val categoryId: UUID,

    val amount: Double,
    val name: String,
    val type: String,
    val invoiceType: String, // add

    @Column("is_pause")
    val isPause: Boolean,

    // val isFreeze: Boolean,

    val scheduler: String,

    @Column("tag_ids")
    val tagIds: String,

    @Column("end_date")
    val endDate: LocalDateTime?,

    val moduleLinker: String?,
    @Column("freeze_scheduler")
    val freezeScheduler: String?,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
    ) : JdbcModel() {
    override fun getId(): UUID {
        return scheduleTransactionId
    }
}

@Component
class JdbcScheduleInvoiceMapper(
    private val objectMapper: ObjectMapper
): IMapper<JdbcScheduleInvoiceModel, ScheduleInvoice> {

    // TODO: Refactor to make the more resiliant an not duplacte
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

    override fun toDomain(model: JdbcScheduleInvoiceModel): ScheduleInvoice {
        val schedulerJson = objectMapper.readValue<Map<String, Any>>(model.scheduler)
        val freezeSchedulerJson = if (
            model.freezeScheduler == "null" || model.freezeScheduler == "[null]" ||
            model.freezeScheduler.isNullOrEmpty() || model.freezeScheduler == "{}" || model.freezeScheduler == "[]"
        ) { null }
        else {  objectMapper.readValue<Map<String, Any>>(model.freezeScheduler) }

        val moduleLinkerJson = if (
            model.moduleLinker == "null" || model.moduleLinker == "[null]" ||
            model.moduleLinker.isNullOrEmpty() || model.moduleLinker == "{}" || model.moduleLinker == "[]"
        ) { null }
        else {  objectMapper.readValue<Map<String, Any>>(model.moduleLinker) }


        val tagIdsSet: Set<UUID> = parseUuidSet(model.tagIds)

        return ScheduleInvoice(
            id = model.id,
            userId = model.userId,
            title = model.name,
            accountId = model.accountId,
            type = ScheduleInvoiceType.fromString(model.type),
            invoiceType = InvoiceType.fromString(model.invoiceType),
            amount = model.amount,
            scheduler = Scheduler.fromMap(schedulerJson),
            categoryId = model.categoryId,
            isPause = model.isPause,
            tagIds =  tagIdsSet.toMutableSet(),
            endDate = model.endDate,
            moduleLinker = moduleLinkerJson.let { ScheduleInvoiceModuleLinker.fromMap(it) },
            freezeScheduler = freezeSchedulerJson?.let {  Scheduler.fromMap(freezeSchedulerJson) },
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: ScheduleInvoice): JdbcScheduleInvoiceModel {
        return JdbcScheduleInvoiceModel(
            scheduleTransactionId = entity.id,
            userId = entity.userId,
            accountId = entity.accountId,
            categoryId = entity.categoryId,
            amount = entity.amount,
            name = entity.title,
            type = entity.type.value,
            invoiceType = entity.invoiceType.value,
            isPause = entity.isPause,
            scheduler = objectMapper.writeValueAsString(entity.scheduler.toMap()),
            tagIds = objectMapper.writeValueAsString(entity.tagIds.map { it.toString() }) ,
            endDate = entity.endDate,
            moduleLinker = objectMapper.writeValueAsString(entity.moduleLinker?.toMap()),
            freezeScheduler = objectMapper.writeValueAsString(entity.freezeScheduler?.toMap()),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "schedule_transaction_id",
        "userId" to "user_id",
        "accountId" to "account_id",
        "categoryId" to "category_id",
        "amount" to "amount",
        "title" to "name",
        "type" to "type",
        "invoiceType" to "invoice_type",
        "isPause" to "is_pause",
        "tagIds" to "jsonb_scalar_array:tag_ids",
        "endDate" to "end_date",

        "scheduler.date" to "scheduler->>'due_date'",
        "scheduler.recurrence.period" to "scheduler->>'recurrence'->>'period'",
        "scheduler.recurrence.interval" to "scheduler->>'recurrence'->>'interval'",

        "freezeScheduler.date" to "freeze_scheduler->>'due_date'",
        "freezeScheduler.recurrence.period" to "freeze_scheduler->>'recurrence'->>'period'",
        "freezeScheduler.recurrence.interval" to "freeze_scheduler->>'recurrence'->>'interval'",

        "moduleLinker.sourceId" to "module_linker->>'source_id'",
        "moduleLinker.module" to "module_linker->>'module'",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "schedule_transactions"

    override fun getSortField(): Set<String> {
        return setOf("scheduler.date", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcScheduleInvoiceModel> = JdbcScheduleInvoiceModel::class.java
}

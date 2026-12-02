package persistences.jbdc_model

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import domain.entities.Invoice
import domain.enums.InvoiceMovementType
import domain.enums.InvoiceStatusType
import domain.enums.InvoiceType
import domain.value_objects.InvoiceDeduction
import domain.value_objects.InvoiceModuleLinker
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDateTime
import java.util.UUID

@Table("invoices")
data class JdbcInvoiceModel(
    @Id
    @get:JvmName("getIdentifier")
    val invoiceId: UUID,
    val userId: UUID,

    @Column("account_id")
    val accountId: UUID,

    val status: String,
    val type: String,
    val movement: String,
    val date: LocalDateTime,

    @Column("is_freeze")
    val isFreeze: Boolean,

    val deductions: String,
    val invoiceModuleLinkers: String,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return invoiceId
    }
}

@Component
class JdbcInvoiceModelMapper(
    private val objectMapper: ObjectMapper
): IMapper<JdbcInvoiceModel, Invoice> {
    override fun toDomain(model: JdbcInvoiceModel): Invoice {
        val deductionsJson: Set<Map<String, Any>> = objectMapper.readValue<List<Map<String, Any>>>(model.deductions).toSet()
        val moduleLinkersJson: Set<Map<String, Any>> = objectMapper.readValue<List<Map<String, Any>>>(model.invoiceModuleLinkers).toSet()

        return Invoice(
            id = model.id,
            userId = model.userId,
            accountId = model.accountId,
            status = InvoiceStatusType.fromString(model.status),
            movement = InvoiceMovementType.fromString(model.movement),
            type = InvoiceType.fromString(model.type),
            deductions = deductionsJson.map { InvoiceDeduction.fromMap(it) }.toMutableSet(),
            moduleLinkers = moduleLinkersJson.map { InvoiceModuleLinker.fromMap(it) }.toMutableList(),
            date = model.date,
            isFreeze = model.isFreeze,
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: Invoice): JdbcInvoiceModel {
        return JdbcInvoiceModel(
            invoiceId = entity.id,
            userId = entity.userId,
            accountId = entity.accountId,
            status = entity.status.value,
            type = entity.type.value,
            movement = entity.movement.value,
            date = entity.date,
            isFreeze = entity.isFreeze,
            deductions = objectMapper.writeValueAsString(entity.deductions.map { it.toMap() }),
            invoiceModuleLinkers =  objectMapper.writeValueAsString(entity.moduleLinkers.map { it.toMap() }),
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "invoice_id",
        "userId" to "user_id",
        "accountId" to "account_id",
        "status" to "status",
        "type" to "type",
        "movement" to "movement",
        "date" to "date",
        "isFreeze" to "is_freeze",
        "moduleLinkers.sourceId" to "jsonb_array:invoice_module_linkers->>'source_id'",
        "moduleLinkers.module" to "jsonb_array:invoice_module_linkers->>'module'",
        "deductions.amount" to "jsonb_array:deductions->>'amount'",
        "deductions.deductionId" to "jsonb_array:deductions->>'deduction_id'",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "invoices"

    override fun getSortField(): Set<String> {
        return setOf("date", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcInvoiceModel> = JdbcInvoiceModel::class.java
}
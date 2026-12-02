package persistences.jbdc_model

import domain.entities.FinanceReport
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Table("finance_reports")
data class JdbcFinanceReportModel(
    @Id
    @get:JvmName("getIdentifier")
    val financeReportId: UUID,
    val userId: UUID,
    val title: String,
    val description: String,
    val date: LocalDate,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return financeReportId
    }
}

@Component
class JdbcFinanceReportModelMapper: IMapper<JdbcFinanceReportModel, FinanceReport> {
    override fun toDomain(model: JdbcFinanceReportModel): FinanceReport {
        return FinanceReport(
            id = model.id,
            userId = model.userId,
            title = model.title,
            description = model.description,
            date = model.date,
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: FinanceReport): JdbcFinanceReportModel {
        return JdbcFinanceReportModel(
            financeReportId = entity.id,
            userId = entity.userId,
            title = entity.title,
            description = entity.description,
            date = entity.date,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "finance_report_id",
        "userId" to "user_id",
        "title" to "title",
        "description" to "description",
        "date" to "date",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "finance_reports"

    override fun getSortField(): Set<String> {
        return setOf("date", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcFinanceReportModel> = JdbcFinanceReportModel::class.java
}
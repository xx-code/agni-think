package persistences.jbdc_model

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import domain.entities.SpendingPeriod
import domain.enums.SpendingPeriodStateType
import domain.value_objects.SnapshotForcastSpendingPeriod
import domain.value_objects.SpendingPeriodItem
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Table("spending_periods")
data class JdbcSpendingPeriodModel(
    @Id
    @get:JvmName("getIdentifier")
    val spendingPeriodId: UUID,
    val userId: UUID,
    @Column("spending_period_template_id")
    val spendingPeriodTemplateId: UUID,
    @Column("start_date")
    val startDate: LocalDate,
    @Column("end_date")
    val endDate: LocalDate,
    @Column("created_date")
    var createdDate: LocalDateTime,
    @Column("updated_date")
    var updatedDate: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return spendingPeriodId
    }
}

@Component
class JdbcSpendingPeriodMapper(
    private val objectMapper: ObjectMapper
): IMapper<JdbcSpendingPeriodModel, SpendingPeriod> {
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


    override fun toDomain(model: JdbcSpendingPeriodModel): SpendingPeriod {
        val entity = SpendingPeriod(
            id = model.spendingPeriodId,
            userId = model.userId,
            spendingPeriodTemplateId = model.spendingPeriodTemplateId,
            startDate = model.startDate,
            endDate = model.endDate
        )
        entity.initDate(model.createdDate, model.updatedDate)

        return entity
    }

    override fun toModel(entity: SpendingPeriod): JdbcSpendingPeriodModel {
        return JdbcSpendingPeriodModel(
            spendingPeriodId = entity.id,
            userId = entity.userId,
            spendingPeriodTemplateId = entity.spendingPeriodTemplateId,
            startDate = entity.startDate,
            endDate = entity.endDate,
            createdDate = entity.createdAt,
            updatedDate = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "spending_period_id",
        "userId" to "user_id",
        "spendingPeriodTemplateId" to "spending_period_template_id",
        "startDate" to "start_date",
        "endDate" to "end_date",

        "createdDate" to "created_date",
        "createdAt" to "created_at",
        "updatedDate" to "updated_date",
        "updatedAt" to "updated_at",
    )

    override fun getTableName(): String = "spending_periods"

    override fun getSortField(): Set<String> {
        return setOf("startDate", "endDate", "createdDate", "updatedDate", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcSpendingPeriodModel> = JdbcSpendingPeriodModel::class.java
}

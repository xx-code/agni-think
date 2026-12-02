package persistences.jbdc_model

import domain.entities.Deduction
import domain.enums.DeductionBaseType
import domain.enums.DeductionModeType
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDateTime
import java.util.UUID

@Table("deductions")
data class JdbcDeductionModel(
    @Id
    @get:JvmName("getIdentifier")
    val deductionId: UUID,
    val userId: UUID,

    val title: String,

    val description: String,
    val base: String,
    val mode: String,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return deductionId
    }
}

@Component
class JdbcDeductionModelMapper: IMapper<JdbcDeductionModel, Deduction> {
    override fun toDomain(model: JdbcDeductionModel): Deduction {
        return Deduction(
            id = model.id,
            userId = model.userId,
            title = model.title,
            base = DeductionBaseType.fromString(model.base),
            mode = DeductionModeType.fromString(model.mode),
            description = model.description,
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: Deduction): JdbcDeductionModel {
        return JdbcDeductionModel(
            deductionId = entity.id,
            userId = entity.userId,
            title = entity.title,
            description = entity.description,
            base = entity.base.value,
            mode = entity.mode.value,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "deduction_id",
        "userId" to "user_id",
        "title" to "title",
        "description" to "description",
        "base" to "base",
        "mode" to "mode",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "deductions"

    override fun getSortField(): Set<String> {
        return setOf("title", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcDeductionModel> = JdbcDeductionModel::class.java
}
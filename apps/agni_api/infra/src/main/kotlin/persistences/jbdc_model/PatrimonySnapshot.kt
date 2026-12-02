package persistences.jbdc_model

import domain.entities.PatrimonySnapshot
import domain.enums.PatrimonySnapshotStatusType
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Table("patrimony_snapshots")
data class JdbcPatrimonySnapshotModel(
    @Id
    @get:JvmName("getIdentifier")
    val patrimonySnapshotId: UUID,

    @Column("patrimony_id")
    val patrimonyId: UUID,

    val balance: Double,
    val date: LocalDate,
    val status: String,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return patrimonySnapshotId
    }
}

@Component
class JdbcPatrimonySnapshotMapper: IMapper<JdbcPatrimonySnapshotModel, PatrimonySnapshot> {
    override fun toDomain(model: JdbcPatrimonySnapshotModel): PatrimonySnapshot {
        return PatrimonySnapshot(
            id = model.id,
            patrimonyId = model.patrimonyId ,
            date = model.date,
            currentBalanceObserved = model.balance,
            status = PatrimonySnapshotStatusType.fromString(model.status),
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: PatrimonySnapshot): JdbcPatrimonySnapshotModel {
        return JdbcPatrimonySnapshotModel(
            patrimonySnapshotId = entity.id,
            patrimonyId = entity.patrimonyId,
            date = entity.date,
            balance = entity.currentBalanceObserved,
            status = entity.status.value,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "patrimony_snapshot_id",
        "patrimonyId" to "patrimony_id",
        "date" to "date",
        "currentBalanceObserved" to "balance",
        "status" to "status",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "patrimony_snapshots"

    override fun getSortField(): Set<String> {
        return setOf("date", "createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcPatrimonySnapshotModel> = JdbcPatrimonySnapshotModel::class.java
}
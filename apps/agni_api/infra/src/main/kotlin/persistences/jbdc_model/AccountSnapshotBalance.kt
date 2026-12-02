package persistences.jbdc_model

import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.time.LocalDateTime
import java.util.UUID

@Table("account_snapshot_balances")
data class JdbcAccountSnapshotBalance(
    @Id
    @get:JvmName("getIdentifier")
    val accountSnapshotBalanceId: UUID,
    val userId: UUID,
    val accountId: UUID,
    val balance: Double,
    val date: LocalDateTime,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return accountSnapshotBalanceId
    }
}
package persistences.jbdc_model

import domain.entities.Profile
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import org.springframework.stereotype.Component
import persistences.IMapper
import java.time.LocalDateTime
import java.util.UUID

@Table("profiles")
data class JdbcProfileModel(
    @Id
    @get:JvmName("getIdentifier")
    val profileId: UUID,

    val userId: UUID,

    @Column("max_wishlist_amount")
    val maxWishlistAmount: Double,

    @Column("fix_spend_percentage")
    val fixSpendPercentage: Double,

    @Column("varial_spend_percentage")
    val varialSpendPercentage: Double,

    @Column("saving_percentage")
    val savingPercentage: Double,
    val balanceBuffer: Double,

    val aiCfoAgentId: String?,

    @Column("created_at")
    val createdAt: LocalDateTime,
    @Column("updated_at")
    val updatedAt: LocalDateTime
) : JdbcModel() {
    override fun getId(): UUID {
        return profileId
    }
}

@Component
class JdbcProfileMapper: IMapper<JdbcProfileModel, Profile> {
    override fun toDomain(model: JdbcProfileModel): Profile {
        return Profile(
            id = model.id,
            userId = model.userId,
            maxWishlistAmount = model.maxWishlistAmount,
            fixSpendPercentage = model.fixSpendPercentage,
            varialSpendPercentage = model.varialSpendPercentage,
            savingPercentage = model.savingPercentage,
            balanceBuffer = model.balanceBuffer,
            aiCfoAgentId = model.aiCfoAgentId,
            createdAt = model.createdAt,
            updatedAt = model.updatedAt
        )
    }

    override fun toModel(entity: Profile): JdbcProfileModel {
        return JdbcProfileModel(
            profileId = entity.id,
            userId = entity.userId,
            maxWishlistAmount = entity.maxWishlistAmount,
            fixSpendPercentage = entity.fixSpendPercentage,
            varialSpendPercentage = entity.varialSpendPercentage,
            balanceBuffer = entity.balanceBuffer,
            savingPercentage = entity.savingPercentage,
            aiCfoAgentId = entity.aiCfoAgentId,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }

    override fun getEntityModelFieldName(): Map<String, String> = mapOf(
        "id" to "profile_id",
        "userId" to "user_id",
        "maxWishlistAmount" to "max_wishlist_amount",
        "fixSpendPercentage" to "fix_spend_percentage",
        "varialSpendPercentage" to "varial_spend_percentage",
        "savingPercentage" to "saving_percentage",
        "balanceBuffer" to "balance_buffer",
        "aiCfoAgentId" to "ai_cfo_agent_id",
        "createdAt" to "created_at",
        "updatedAt" to "updated_at"
    )

    override fun getTableName(): String = "profiles"

    override fun getSortField(): Set<String> {
        return setOf("createdAt", "updatedAt")
    }

    override fun getModelClass(): Class<JdbcProfileModel> = JdbcProfileModel::class.java
}
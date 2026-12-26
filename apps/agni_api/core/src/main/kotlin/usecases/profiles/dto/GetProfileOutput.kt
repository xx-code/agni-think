package usecases.profiles.dto

import java.util.UUID

data class GetProfileOutput(
    val id: UUID,
    val maxWishlistAmount: Double,
    val fixSpendPercentage: Double,
    val varialSpendPercentage: Double,
    val savingPercentage: Double,
    val balanceBuffer: Double,
    val cfoAiAgentId: String?
)
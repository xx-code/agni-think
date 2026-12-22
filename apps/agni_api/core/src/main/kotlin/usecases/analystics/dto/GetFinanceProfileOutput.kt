package usecases.analystics.dto

import domain.enums.WealthIndicatorType
import usecases.profiles.dto.GetProfileOutput
import java.time.LocalDate
import java.time.LocalDateTime

data class AccountInfoOutput(
    val accountName: String,
    val accountType: String,
    val balance: Double,
    val accountDetailRule: String,
    val isLiquidity: Boolean
)

data class PrincipeToFollowOutput(
    val title: String,
    val ruleToFollow: String
)

data class ComingSpendingOutput(
    val title: String,
    val amount: Double,
    val dueDate: LocalDateTime
)

data class ComingRevenueOutput(
    val title: String,
    val amount: Double,
    val dueDate: LocalDateTime
)

data class SpendingPeriodOutput(
    val startDate: LocalDate,
    val endDate: LocalDate
)

data class IncomeSourceOutput(
    val title: String,
    val type: String,
    val grossAmount: Double?,
    val estimateNextNetAmount: Double,
    val estimatedFutureOccurrences: Int,
    val confidence: Int,
)

data class GetFinanceProfileOutput (
    val currentBalanceTotalWithFreeze: Double,
    val currentCreditUtilization: String,
    val accountInfos: List<AccountInfoOutput>,
    val principles: List<PrincipeToFollowOutput>,
    val comingSpending: List<ComingSpendingOutput>,
    val comingRevenue: List<ComingRevenueOutput>,
    val incomeSources: List<IncomeSourceOutput>,
    val spendingPeriod: SpendingPeriodOutput,
    val wealthIndicator: WealthIndicatorType,
    val valueWealthIndicator: Double,
    val descriptionWealthIndicator: String,
    val totalNetworth: Double,
    val totalAsset: Double,
    val totalLiability: Double,
    val userProfile: GetProfileOutput
)
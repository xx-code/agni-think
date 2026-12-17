package usecases.analystics.dto

import java.time.LocalDate
import java.util.UUID

data class SavingAdditionalIncomeInput(
    val savingAccountId: UUID,
    val amount: Double
)

data class ForcastSpendingInput(
    val startDate: LocalDate,
    val endDate: LocalDate,
    val savingAdditionalIncome: List<SavingAdditionalIncomeInput>,
    val budgetIds: List<UUID>,
    val computeWithContributions: Boolean = false,
    val overrideAccountsBalance: Double? = null,
    val savingRate: Double? = null,
)
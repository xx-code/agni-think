package usecases.bank_registers.dto

import java.time.LocalDateTime
import java.util.UUID

data class GetExternalTransactionBankOutput(
    val id: UUID,
    val bankAccountId: String,
    val appAccountId: UUID,
    val amount: Double,
    val dateTransaction: LocalDateTime,
    val merchantName: String,
    val categoryPrimary: String,
    val categoryDetail: String,
    val isTreated: Boolean
)

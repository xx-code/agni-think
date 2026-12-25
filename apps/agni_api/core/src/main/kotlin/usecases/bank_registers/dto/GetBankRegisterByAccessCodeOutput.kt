package usecases.bank_registers.dto

import domain.enums.BankRegisterStatusType
import java.util.UUID

data class AccountLinkerOutput(
    val accountId: UUID? = null,
    val accountName: String,
    val bankRegisterId: String,
    val bankAccountName: String
)
data class GetBankRegisterOutput(
    val id: UUID,
    val institutionId: String,
    val title: String,
    val accessCode: String,
    val cursor: String,
    val status: String,
    val accounts: List<AccountLinkerOutput>
)
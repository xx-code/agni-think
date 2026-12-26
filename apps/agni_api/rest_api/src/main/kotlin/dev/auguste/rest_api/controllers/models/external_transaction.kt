package dev.auguste.rest_api.controllers.models

import usecases.invoices.dto.AddExternalTransactionInput
import org.springframework.format.annotation.DateTimeFormat
import usecases.invoices.dto.TreatExternalTransactionsInput
import java.time.LocalDateTime
import java.util.UUID

data class ApiAppExternalTransactionModel(
    val transactionId: String,
    val accountId: String,
    val amount: Double,
    @field:DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
    val dateTransaction: LocalDateTime,
    val merchantName: String? = "",
    val categoryPrimary: String? = "",
    val categoryDetail: String? = "",
    val isTreated: Boolean = false
)

data class TreatedExternalTransRequest(
    val externalTransactionIds: List<UUID>
) {
    fun toUseCase(): TreatExternalTransactionsInput {
        return TreatExternalTransactionsInput(externalTransactionIds)
    }
}

fun mapApiExternalTransactionModel(apiTransaction: ApiAppExternalTransactionModel): AddExternalTransactionInput {
    return AddExternalTransactionInput(
        accountId = apiTransaction.accountId,
        transactionId = apiTransaction.transactionId,
        amount = apiTransaction.amount,
        dateTransaction = apiTransaction.dateTransaction,
        merchantName = apiTransaction.merchantName ?: "",
        categoryPrimary = apiTransaction.categoryPrimary ?: "",
        categoryDetail = apiTransaction.categoryDetail ?: "",
        isTreated = apiTransaction.isTreated
    )
}

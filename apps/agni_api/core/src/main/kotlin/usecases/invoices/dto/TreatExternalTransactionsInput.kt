package usecases.invoices.dto

import java.util.UUID

data class TreatExternalTransactionsInput(
    val externalTransIds: List<UUID> = emptyList()
)

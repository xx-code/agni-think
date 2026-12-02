package usecases.schedule_Invoices.dto

import adapters.dto.QueryFilter
import domain.enums.ScheduleInvoiceType

data class GetAllScheduleInvoiceInput(
    val queryFilter: QueryFilter,
    val types: Set<ScheduleInvoiceType> = emptySet()
)

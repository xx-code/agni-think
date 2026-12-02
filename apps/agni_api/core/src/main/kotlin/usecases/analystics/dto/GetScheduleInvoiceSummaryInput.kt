package usecases.analystics.dto

import domain.enums.ScheduleInvoiceType
import java.time.LocalDate
import java.time.LocalDateTime

data class GetScheduleInvoiceSummaryInput(
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val types: Set<ScheduleInvoiceType> = emptySet()
)
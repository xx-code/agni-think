package usecases.analystics.dto

import adapters.dto.QueryFilter
import java.time.LocalDateTime

data class GetSpendByCategoryInput(
    val startDate: LocalDateTime,
    val endDate: LocalDateTime,
    val query: QueryFilter,
)

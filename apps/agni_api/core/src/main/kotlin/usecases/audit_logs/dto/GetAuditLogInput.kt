package usecases.audit_logs.dto

import adapters.dto.QueryFilter
import domain.enums.AuditLogActionType

data class GetAuditLogInput(
    var queryFilter: QueryFilter,
    val action: AuditLogActionType? = null
)

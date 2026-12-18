package dev.auguste.rest_api.controllers

import adapters.dto.QueryFilter
import domain.enums.AuditLogActionType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import usecases.audit_logs.dto.GetAuditLogInput
import usecases.audit_logs.dto.GetAuditLogOutput
import usecases.dto.ListOutput
import usecases.interfaces.IUseCase

@RestController
@RequestMapping("/v2/audit-logs")
class AuditLogController(
    private val getAllAuditLogsUc: IUseCase<GetAuditLogInput, ListOutput<GetAuditLogOutput>>,
) {

    @GetMapping
    suspend fun getAllAuditLogs(queryFilter: QueryFilter, actionType: String? = null): ResponseEntity<ListOutput<GetAuditLogOutput>> {
        val res = getAllAuditLogsUc.execute(GetAuditLogInput(
            queryFilter,
            actionType?.let {  AuditLogActionType.fromString(it) }
        )).getOrThrow()
        return ResponseEntity.ok(
            res
        )
    }
}
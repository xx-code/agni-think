package usecases.audit_logs

import adapters.IAuthenticateAdapter
import adapters.dto.QueryFilter
import adapters.dto.QuerySortBy
import adapters.repositories.IRepository
import adapters.repositories.QueryComparator
import adapters.repositories.QueryExtendBuilder
import domain.entities.AuditLog
import usecases.UseCase
import usecases.audit_logs.dto.GetAuditLogInput
import usecases.audit_logs.dto.GetAuditLogOutput
import usecases.dto.ListOutput

class GetAllAuditLogs(
    private val auditLogRepo: IRepository<AuditLog>,
    auth: IAuthenticateAdapter
): UseCase<GetAuditLogInput, ListOutput<GetAuditLogOutput>>(auth = auth) {
    override suspend fun process(input: GetAuditLogInput): ListOutput<GetAuditLogOutput> {
        val currentUser = getCurrentUser()
        val condition = QueryExtendBuilder<AuditLog>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)

        if (input.action != null)
            condition.addCondition("action", QueryComparator.Equal, input.action.value)

        val query = QueryFilter(
            input.queryFilter.offset,
            input.queryFilter.limit,
            input.queryFilter.queryAll,
            QuerySortBy("performAt", false)
        )
        val logs = auditLogRepo.getAll(query, condition)

        return ListOutput(
            items = logs.items.map {
                GetAuditLogOutput(
                    it.id,
                    it.module,
                    it.description,
                    it.userId,
                    it.action.toString(),
                    it.success,
                    it.performAt
                ) },
            total = logs.total
        )
    }
}
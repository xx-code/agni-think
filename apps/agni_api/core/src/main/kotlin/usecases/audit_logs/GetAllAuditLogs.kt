package usecases.audit_logs

import adapters.IAuthenticateAdapter
import adapters.dto.QueryFilter
import adapters.repositories.IRepository
import adapters.repositories.QueryComparator
import adapters.repositories.QueryExtendBuilder
import domain.entities.AuditLog
import usecases.UseCase
import usecases.audit_logs.dto.GetAuditLogOutput
import usecases.dto.ListOutput

class GetAllAuditLogs(
    private val auditLogRepo: IRepository<AuditLog>,
    auth: IAuthenticateAdapter
): UseCase<QueryFilter, ListOutput<GetAuditLogOutput>>(auth = auth) {
    override suspend fun process(input: QueryFilter): ListOutput<GetAuditLogOutput> {
        val currentUser = getCurrentUser()
        val condition = QueryExtendBuilder<AuditLog>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
        
        input.sortBy.by = "performAt"

        val logs = auditLogRepo.getAll(input, condition)

        return ListOutput(
            items = logs.items.map { GetAuditLogOutput(it.id, it.module, it.description, it.userId, it.action, it.performAt) },
            total = logs.total
        )
    }
}
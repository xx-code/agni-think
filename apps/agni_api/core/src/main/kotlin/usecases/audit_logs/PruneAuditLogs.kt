package usecases.audit_logs

import adapters.IAuthenticateAdapter
import adapters.dto.QueryFilter
import adapters.events.IEventRegister
import adapters.repositories.IRepository
import adapters.repositories.IUnitOfWork
import adapters.repositories.QueryComparator
import adapters.repositories.QueryExtendBuilder
import domain.entities.AuditLog
import domain.entities.Fund
import domain.entities.Notification
import domain.entities.ScheduleInvoice
import domain.enums.AuditLogActionType
import usecases.UseCase
import usecases.dto.BackgroundTaskOut
import usecases.funds.dto.DecreaseFundInput
import usecases.interfaces.IUseCase
import java.time.LocalDateTime

class PruneAuditLogs(
    private val auditLogRepo: IRepository<AuditLog>,
    uow: IUnitOfWork
): UseCase<Unit, BackgroundTaskOut>(uow) {
    override suspend fun process(input: Unit): BackgroundTaskOut {
        val passDate = LocalDateTime.now().minusDays(30)
        val condition = QueryExtendBuilder<AuditLog>()
            .addCondition("performAt", QueryComparator.LesserOrEquals, passDate)

        auditLogRepo.deleteManyBy(condition)
        auditLogRepo.create(
            AuditLog(
                module = "BACKGROUND_TASK",
                description = "Pruning audit logs",
                userId = Notification.SYSTEM_USER_ID,
                action = AuditLogActionType.DELETE,
            )
        )

        return BackgroundTaskOut("Prune Audit Logs")
    }
}
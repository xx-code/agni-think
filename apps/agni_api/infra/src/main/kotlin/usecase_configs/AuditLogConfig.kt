package usecase_configs

import adapters.IAuthenticateAdapter
import adapters.repositories.IRepository
import adapters.repositories.IUnitOfWork
import domain.entities.AuditLog
import io.lettuce.core.MigrateArgs.Builder.auth
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import usecases.UseCase
import usecases.audit_logs.GetAllAuditLogs
import usecases.audit_logs.PruneAuditLogs
import usecases.audit_logs.dto.GetAuditLogInput
import usecases.audit_logs.dto.GetAuditLogOutput
import usecases.dto.BackgroundTaskOut
import usecases.dto.ListOutput

@Configuration
class AuditLogConfig {

    @Bean
    fun getAllAuditLogConfig(
        auditLogRepo: IRepository<AuditLog>,
        auth: IAuthenticateAdapter
    ): UseCase<GetAuditLogInput, ListOutput<GetAuditLogOutput>> {
        return GetAllAuditLogs(auditLogRepo, auth)
    }

    @Bean
    fun prune30daysLogs(
        auditLogRepo: IRepository<AuditLog>,
        uow: IUnitOfWork
    ): UseCase<Unit, BackgroundTaskOut>{
        return PruneAuditLogs(
            auditLogRepo,
            uow,
        )
    }
}
package usecase_configs

import adapters.IAuthenticateAdapter
import adapters.repositories.IRepository
import domain.entities.AuditLog
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import usecases.UseCase
import usecases.audit_logs.GetAllAuditLogs
import usecases.audit_logs.dto.GetAuditLogInput
import usecases.audit_logs.dto.GetAuditLogOutput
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
}
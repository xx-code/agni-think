package usecases.invoices

import adapters.IAuthenticateAdapter
import usecases.UseCase
import adapters.events.EventType
import adapters.events.IEventRegister
import adapters.events.contents.NotificationEventContent
import adapters.events.contents.NotificationType
import adapters.repositories.IRepository
import domain.entities.ExternalTransaction
import usecases.invoices.dto.TreatExternalTransactionsInput

class TreatExternalTransactions(
    private val externalTransactionRepo: IRepository<ExternalTransaction>,
    private val eventRegister: IEventRegister,
    auth: IAuthenticateAdapter
): UseCase<TreatExternalTransactionsInput, Unit>(auth=auth) {
    override suspend fun process(input: TreatExternalTransactionsInput) {
        if (input.externalTransIds.isEmpty())
            return Unit

        var externalTransactions = externalTransactionRepo.getManyByIds(input.externalTransIds.toSet())

        if (externalTransactions.isEmpty())
            return Unit

        externalTransactions.forEach { it.isTreated = true }
        externalTransactionRepo.updateMany(externalTransactions)

        eventRegister.notify(
            EventType.NOTIFICATION,
            content = NotificationEventContent(
                title = "Nouvelle transactions (${input.externalTransIds.size})",
                message = "Les transactions bancaire on ete ajouter dans le systeme",
                type = NotificationType.Success,
                userId = externalTransactions.first().userId,
            )
        )
    }
}
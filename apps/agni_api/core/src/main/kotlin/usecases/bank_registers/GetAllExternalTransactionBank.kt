package usecases.bank_registers

import adapters.IAuthenticateAdapter
import adapters.dto.QueryFilter
import adapters.repositories.IRepository
import adapters.repositories.QueryComparator
import adapters.repositories.QueryExtendBuilder
import domain.entities.BankRegister
import domain.entities.ExternalTransaction
import usecases.UseCase
import usecases.bank_registers.dto.GetExternalTransactionBankOutput
import usecases.dto.ListOutput

class GetAllExternalTransactionBank(
    private val bankRegisterRepo: IRepository<BankRegister>,
    private val externalTransactionRepo: IRepository<ExternalTransaction>,
    auth: IAuthenticateAdapter
): UseCase<Unit, ListOutput<GetExternalTransactionBankOutput>>(auth = auth) {
    override suspend fun process(input: Unit): ListOutput<GetExternalTransactionBankOutput> {
        val currentUser = getCurrentUser()

        val bankCondition = QueryExtendBuilder<BankRegister>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
        val bankRegisters = bankRegisterRepo.getAll(QueryFilter.queryAll(), bankCondition)

        val linkedBankAccounts = bankRegisters.items
            .flatMap { it.accountsLinked }
            .filter { it.accountId != null }
            .associate { it.bankAccountId to it.accountId!! }

        if (linkedBankAccounts.isEmpty())
            return ListOutput(items = emptyList(), total = 0)

        val txCondition = QueryExtendBuilder<ExternalTransaction>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
            .addCondition("isTreated", QueryComparator.Equal, false)
        val externalTransactions = externalTransactionRepo.getAll(QueryFilter.queryAll(), txCondition)

        val items = externalTransactions.items
            .mapNotNull { tx ->
                val appAccountId = linkedBankAccounts[tx.accountId] ?: return@mapNotNull null
                GetExternalTransactionBankOutput(
                    id = tx.id,
                    bankAccountId = tx.accountId,
                    appAccountId = appAccountId,
                    amount = tx.amount,
                    dateTransaction = tx.dateTransaction,
                    merchantName = tx.merchantName,
                    categoryPrimary = tx.categoryPrimary,
                    categoryDetail = tx.categoryDetail,
                    isTreated = tx.isTreated
                )
            }

        return ListOutput(items = items, total = items.size.toLong())
    }
}

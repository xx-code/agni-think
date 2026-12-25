package adapters

import adapters.repositories.IRepository
import adapters.repositories.IUnitOfWork
import com.plaid.client.model.PlaidError
import com.plaid.client.model.RemovedTransaction
import com.plaid.client.model.Transaction
import com.plaid.client.model.TransactionsSyncRequest
import configs.PlaidAuth
import domain.entities.AuditLog
import domain.entities.BankRegister
import domain.entities.ExternalTransaction
import domain.entities.Notification
import domain.enums.AuditLogActionType
import domain.enums.BankRegisterStatusType
import domain.exceptions.UnExpectedException
import exceptions.PlaidItemLoginRequiredException
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.util.UUID

@Component
class PlaidBankingHandler(
    private val bankRegisterRepo: IRepository<BankRegister>,
    private val auditLogRepo: IRepository<AuditLog>,
    private val externalTransactionRepo: IRepository<ExternalTransaction>,
    private val notificationRepo: IRepository<Notification>,
    private val plaid: PlaidAuth,
    private val uow: IUnitOfWork
): IBankingHandlerAdapter {

    final val LOOP_READ_MAX_TRY = 10000

    data class ReadTransactionModel(
        val hasMore: Boolean,
        val added: List<Transaction>,
        val modified: List<Transaction>,
        val removed: List<RemovedTransaction>,
        val nextCursor: String
    )

    data class LoopReadTransactionModel(
        val newCursor: String,
        val externalTransactions: List<ExternalTransaction>
    )

    private fun readTransaction(cursor: String, accessToken: String, count: Int=100): ReadTransactionModel {
        val request = TransactionsSyncRequest()
        request.accessToken = accessToken
        request.count = count
        request.cursor = cursor
        val response = plaid.getClient()
            .transactionsSync(request)
            .execute()

        if (response.isSuccessful) {
            val resBody = response.body()!!
            return ReadTransactionModel(
                hasMore = resBody.hasMore,
                resBody.added,
                resBody.modified,
                resBody.removed,
                resBody.nextCursor
            )
        }

        plaid.handlePlaidError(response)
    }

    private fun loopTransactions(userId: UUID, accessToken: String, initCursor: String = "", isInitRequest: Boolean = false, iterations: Int? = null): LoopReadTransactionModel {
        var cursor = initCursor
        val seenIds = mutableSetOf<String>()
        val transactions = mutableListOf<Transaction>()
        var hasMore = true
        var iterationCount = 0

        while(hasMore && iterationCount < LOOP_READ_MAX_TRY) {
            val res = readTransaction(cursor, accessToken)
            for(transaction in res.added) {
                if (transaction.pending == true)
                    continue

                val tid = transaction.transactionId
                if (seenIds.contains(tid))
                    continue

                seenIds.add(tid)
                transactions.add(transaction)
            }

            cursor = res.nextCursor
            hasMore = res.hasMore
            iterationCount++
        }

        val newExternalTransactions = mutableListOf<ExternalTransaction>()
        val timeNow = LocalDateTime.now().toLocalTime()
        for (transaction in transactions) {
            val extTrs = ExternalTransaction(
                userId = userId,
                transactionId = transaction.transactionId,
                accountId = transaction.accountId,
                amount = transaction.amount,
                dateTransaction = transaction.date.atTime(timeNow),
                merchantName = transaction.merchantName ?: "",
                categoryPrimary = transaction.personalFinanceCategory?.primary ?: "",
                categoryDetail = transaction.personalFinanceCategory?.detailed ?: "",
                isTreated = false
            )
            newExternalTransactions.add(extTrs)
        }

        return LoopReadTransactionModel(
            cursor,
            newExternalTransactions
        )
    }

    override suspend fun syncBankTransactions(bankRegisters: List<BankRegister>) {
        val newExternalTransactions = mutableListOf<ExternalTransaction>()
        val banksToUpdate = mutableListOf<BankRegister>()

        for (bank in bankRegisters) {
            try {
                val res = loopTransactions(bank.userId, bank.accessCode, bank.cursor)
                bank.cursor = res.newCursor
                bank.status = BankRegisterStatusType.ACTIVE
                banksToUpdate.add(bank)
                newExternalTransactions.addAll(res.externalTransactions)
            } catch(ex: PlaidItemLoginRequiredException)  {
                bank.status = BankRegisterStatusType.NEED_AUTH
                uow.execute {
                    bankRegisterRepo.update(bank)
                    auditLogRepo.create(AuditLog(
                        userId = bank.userId,
                        module = "EXTERNAL_PLAID",
                        description = "item login required for bankRegisterId=${bank.id}; skipping sync",
                        action = AuditLogActionType.UPDATE,
                        success = false,
                    ))
                    notificationRepo.create(Notification(
                        userId = bank.userId,
                        title = "Compte bancaire connexion echect",
                        content = "a besoin d'etre reconnecter",
                    ))
                }
            } catch(ex: Exception) {
                bank.status = BankRegisterStatusType.UN_ACTIVE
                uow.execute {
                    bankRegisterRepo.update(bank)
                    auditLogRepo.create(AuditLog(
                        userId = bank.userId,
                        module = "EXTERNAL_PLAID",
                        description = "sync failed for bankRegisterId=${bank.id}; status set to UN_ACTIVE; error=${ex.message}",
                        action = AuditLogActionType.UPDATE,
                        success = false,
                    ))
                }
            }
        }

        if (banksToUpdate.isNotEmpty() || newExternalTransactions.isNotEmpty()) {
            uow.execute {
                bankRegisterRepo.updateMany(banksToUpdate)
                auditLogRepo.createMany(newExternalTransactions.map {
                    AuditLog(
                        userId = it.userId,
                        module = "EXTERNAL_PLAID",
                        description = "sync bank transaction merchant:${it.merchantName}; amount:${it.amount}; category:${it.categoryPrimary}-${it.categoryDetail}; date:${it.dateTransaction}",
                        action = AuditLogActionType.CREATE,
                    )
                })
                externalTransactionRepo.createMany(newExternalTransactions)
            }
        }
    }
}

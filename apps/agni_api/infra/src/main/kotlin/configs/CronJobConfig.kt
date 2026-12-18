package configs

import usecases.dto.BackgroundTaskOut
import usecases.dto.Result
import usecases.interfaces.IUseCase
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import usecases.bank_registers.dto.SyncBankTransactionInput
import usecases.funds.FundAutoCurate

@Service
@ConditionalOnProperty(
    name = ["agni.startup.enabled"],
    havingValue = "true",
    matchIfMissing = true
)
class CronJobOrchestratorEach12h(
    @Qualifier("applyScheduleInvoice")
    private val applyScheduleInvoiceUseCase: IUseCase<Unit, BackgroundTaskOut>,
    @Qualifier("removeFreezeInvoice")
    private val removeFreezeInvoice: IUseCase<Unit, BackgroundTaskOut>,
    @Qualifier("updateDueBudget")
    private val updateBudgetDueDate: IUseCase<Unit, BackgroundTaskOut>,
    @Qualifier("applySpendingPeriodTemplate")
    private val applySpendingPeriodTemplate: IUseCase<Unit, BackgroundTaskOut>,
    @Qualifier("makeProvisionInstallment")
    private val makeProvisionInstallment: IUseCase<Unit, BackgroundTaskOut>,
    @Qualifier("syncGoal")
    private val syncGoal: IUseCase<Unit, BackgroundTaskOut>,
    @Qualifier("fundAutoCurate")
    private val fundAutoCurate: IUseCase<Unit, BackgroundTaskOut>,
    @Qualifier("syncBankTransactionsTask")
    private val syncBankTransactionsTask: IUseCase<Unit, BackgroundTaskOut>,
    @Qualifier("prune30daysLogs")
    private val prune30daysLogs: IUseCase<Unit, BackgroundTaskOut>,
) : ApplicationRunner {

    private val logger = LoggerFactory.getLogger(javaClass)
    private val mutex = Mutex()

    private suspend fun executeTask(taskName: String, action: suspend () -> Result<BackgroundTaskOut>) {
        try {
            val result = action().getOrThrow()
            logger.info("[*] Finished cron {}; info: {}", taskName, result.message)
        } catch (e: Exception) {
            logger.error("[!] Error while executing $taskName", e)
        }
    }

    private suspend fun executeAll() {
        if (!mutex.tryLock()) {
            logger.warn("[!] Previous cron execution is still running. Skipping this execution to avoid overlap.")
        }

        try {
            logger.info("[*] Starting batch tasks execution...")
            executeTask("provision make installment fund") { makeProvisionInstallment.execute(Unit) }
            executeTask("schedule invoice") { applyScheduleInvoiceUseCase.execute(Unit) }
            executeTask("remove freeze invoice") { removeFreezeInvoice.execute(Unit) }
            executeTask("update budget due date") { updateBudgetDueDate.execute(Unit) }
            executeTask("spending period template") { applySpendingPeriodTemplate.execute(Unit) }
            executeTask("sync goal") { syncGoal.execute(Unit) }
            executeTask("auto fund curate") { fundAutoCurate.execute(Unit) }
            executeTask("Prune 30 days audit Logs") { prune30daysLogs.execute(Unit) }
        } finally {
            mutex.unlock()
        }
    }
    private suspend fun executeAll3h() {
        executeTask("Sync data plaid") {syncBankTransactionsTask.execute(Unit)}
    }

    @Scheduled(cron = "0 0 */12 * * *")
    fun schedule12h() {
        logger.info("[SCHEDULE] Running 12-hour cron schedule")
        runBlocking { executeAll() }
    }

    @Scheduled(cron = "0 0 */3 * * *")
    fun schedule3h() {
        logger.info("[SCHEDULE] Running 3-hour cron schedule")
        runBlocking {
            executeAll3h()
        }
    }

    override fun run(args: ApplicationArguments) {
        logger.info("[STARTUP] Applying initial startup cron tasks")
        runBlocking { executeAll() }
    }
}
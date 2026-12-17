package usecases.analystics

import adapters.IAuthenticateAdapter
import usecases.UseCase
import adapters.dto.QueryFilter
import adapters.repositories.IRepository
import adapters.repositories.QueryExtendBuilder
import adapters.repositories.QueryComparator
import domain.entities.Account
import domain.entities.Budget
import domain.exceptions.NotFoundException
import domain.exceptions.ValidationException
import domain.entities.Profile
import domain.entities.Provision
import domain.entities.Fund
import domain.entities.ScheduleInvoice
import usecases.analystics.dto.ForcastSpendingInput
import usecases.analystics.dto.ForcastSpendingOutput
import usecases.analystics.dto.SavingAdditionalIncomeInput
import usecases.interfaces.IUseCase
import usecases.invoices.dto.GetBalanceInput
import usecases.invoices.dto.GetBalanceOutput
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlin.math.abs
import domain.enums.AccountType
import domain.enums.InvoiceType
import domain.enums.PeriodType
import domain.enums.ScheduleInvoiceModuleLinkerType
import domain.enums.ScheduleInvoiceType
import usecases.analystics.dto.ForcastItemOutput
import kotlin.collections.filter

class ForcastSpending(
    private val scheduleInvoiceRepo: IRepository<ScheduleInvoice>,
    private val accountRepo: IRepository<Account>,
    private val budgetRepo: IRepository<Budget>,
    private val profileRepo: IRepository<Profile>,
    private val provisionRepo: IRepository<Provision>,
    private val fundRepo: IRepository<Fund>,
    private val getBalance: IUseCase<GetBalanceInput, GetBalanceOutput>,
    auth: IAuthenticateAdapter
): UseCase<ForcastSpendingInput, ForcastSpendingOutput>(auth = auth) {

    private data class ForecastSchedule(
        val description: String,
        val total: Double
    )

    override suspend fun process(input: ForcastSpendingInput): ForcastSpendingOutput {
        val currentUser = getCurrentUser()
        val accountCondition = QueryExtendBuilder<Account>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
        val accounts = accountRepo.getAll(QueryFilter.queryAll(), accountCondition)
        var currentBalance = input.overrideAccountsBalance ?: getCurrentBalance(accounts.items)

        val budgets = budgetRepo.getManyByIds(input.budgetIds.toSet())

        val budgetExpenses = getBudgetExpense(budgets, input.startDate, input.endDate, getBalance)
        val totalBudgetExpense = budgetExpenses.sumOf { it.remaining }

        val scheduleInvoiceCondition = QueryExtendBuilder<ScheduleInvoice>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
            .addCondition("isPause", QueryComparator.Equal, false)
            .addCondition("scheduler.date", QueryComparator.LesserOrEquals, input.endDate.atStartOfDay())
        val scheduleInvoices = scheduleInvoiceRepo.getAll(QueryFilter.queryAll(), scheduleInvoiceCondition)

        val provisionIds = scheduleInvoices.items.filter { it.moduleLinker?.module == ScheduleInvoiceModuleLinkerType.PROVISION  }.mapNotNull { it.moduleLinker?.sourceId }
        val provisions = provisionRepo.getManyByIds(provisionIds.toSet()).filter { it.paymentInfo != null && it.paymentInfo!!.endDate >= LocalDate.now() }
        val fundIds = provisions.mapNotNull { it.fundAmortizationId }
        val funds = fundRepo.getManyByIds(fundIds.toSet())

        val provisionsById = provisions.associateBy { it.id }
        val fundsById = funds.associateBy { it.id }

        val scheduleIncomes = scheduleInvoices.items.filter { it.invoiceType == InvoiceType.INCOME }
        val incomeItems = getScheduleTotal(scheduleIncomes, fundsById, provisionsById, input.startDate, input.endDate)
        val income = incomeItems.sumOf { it.total }

        val scheduleFix = scheduleInvoices.items.filter { it.invoiceType == InvoiceType.FIXED_COST && it.type == ScheduleInvoiceType.STANDARD }
        val fixExpenseItems = getScheduleTotal(scheduleFix, fundsById, provisionsById, input.startDate, input.endDate)
        val fixExpense = fixExpenseItems.sumOf { it.total }

        val scheduleVariables = scheduleInvoices.items.filter { it.invoiceType == InvoiceType.VARIABLE_COST && it.type == ScheduleInvoiceType.STANDARD }
        val variableExpenseItems = getScheduleTotal(scheduleVariables, fundsById, provisionsById, input.startDate, input.endDate)
        val variableExpense = variableExpenseItems.sumOf { it.total }

        val scheduleContributions = scheduleInvoices.items.filter { it.invoiceType == InvoiceType.OTHER && it.type == ScheduleInvoiceType.SAVING }
        val contributionItems = getScheduleTotal(scheduleContributions, fundsById, provisionsById, input.startDate, input.endDate)
        val contribution = contributionItems.sumOf { it.total }


        val freezeBalanceToRemove = getBalance.processDirect(GetBalanceInput(
            userId = currentUser.id,
            isFreeze = true,
            startDate = input.startDate.atStartOfDay(),
            endDate = input.endDate.atStartOfDay()
        ))
        val freezeExpense = getPlanFreezeExpense(scheduleInvoices.items, input.startDate, input.endDate)

        val condition  = QueryExtendBuilder<Profile>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
        val profile = profileRepo.getAll(QueryFilter.queryAll(), condition).items.firstOrNull()
            ?: throw NotFoundException.SingleEntity(currentUser.id, "profile")
        var savingRate = profile.savingPercentage
        if (input.savingRate != null)
            savingRate = input.savingRate

        val saving = income * (savingRate/100.00)

        val additionalIncome = getAdditionalSavingAmount(input.savingAdditionalIncome, accounts.items)

        currentBalance += additionalIncome + abs(freezeBalanceToRemove.balance)

        val totalIncome = income + currentBalance
        var totalExpense = fixExpense + variableExpense + freezeExpense + totalBudgetExpense + saving

        if (input.computeWithContributions)
            totalExpense += contribution

        val remain = totalIncome - totalExpense

        return ForcastSpendingOutput(
            currentBalance = currentBalance,
            remainAmount = remain,
            totalExpectedIncome = totalIncome,
            totalExpectedExpense = totalExpense,
            expectedIncome = income,
            expectedFixExpense = fixExpense,
            expectedVariableExpense = variableExpense,
            expectedPlanFreezeExpense = freezeExpense,
            expectedBudgetExpense = totalBudgetExpense,
            expectedSaving = saving,
            expectedContribution = contribution,
            incomes = incomeItems.map { ForcastItemOutput(it.description, it.total) },
            fixExpenses = fixExpenseItems.map { ForcastItemOutput(it.description, it.total) },
            variableExpenses = variableExpenseItems.map { ForcastItemOutput(it.description, it.total) },
            freezeExpenses = scheduleInvoices.items.filter { it.type == ScheduleInvoiceType.FREEZE && it.getFreezeEndDate() > input.endDate }.map {  ForcastItemOutput(it.title, it.amount) },
            contributions = contributionItems.map { ForcastItemOutput(it.description, it.total) },
            budgetExpenses= budgetExpenses.map { ForcastItemOutput(it.title, it.remaining) }
        )
    }

    private fun getAdditionalSavingAmount(
        additionalAccounts: List<SavingAdditionalIncomeInput>,
        accounts: List<Account>
    ): Double {
        val savingAccountsById = accounts
            .filter { it.detail.getType() == AccountType.SAVING }
            .associateBy { it.id }

        val missingAccountIds = additionalAccounts
            .map { it.savingAccountId }
            .filterNot { savingAccountsById.containsKey(it) }

        if (missingAccountIds.isNotEmpty()) {
            throw NotFoundException.ManyEntities(missingAccountIds, "account")
        }

        for (additional in additionalAccounts) {
            val account = savingAccountsById.getValue(additional.savingAccountId)
            if (additional.amount > account.balance) {
                throw ValidationException.ForcastAdditionalSavingAmountMustLessThanBalance(account.balance, additional.amount)
            }
        }

        return additionalAccounts.sumOf { it.amount }
    }

    private fun getScheduleTotal(scheduleInvoices: List<ScheduleInvoice>, fundsById: Map<UUID, Fund>, provisionsById: Map<UUID, Provision>, startDate: LocalDate, endDate: LocalDate): List<ForecastSchedule> {
        val result = mutableListOf<ForecastSchedule>()

        val activeSchedules = scheduleInvoices.filter { scheduleInvoice ->
            scheduleInvoice.scheduler.upgradeDate(startDate.atStartOfDay()) >= startDate.atStartOfDay()
        }

        for (schedule in activeSchedules) {
            var scheduleStartDate = schedule.scheduler.date
            if (scheduleStartDate < startDate.atStartOfDay())
                scheduleStartDate = schedule.scheduler.upgradeDate(startDate.atStartOfDay())
            val occurrence = schedule.scheduler.repeater?.computeOccurrences(scheduleStartDate.toLocalDate(), endDate) ?: 1

            val provision = provisionsById[schedule.moduleLinker?.sourceId]
            val fund = provision?.fundAmortizationId?.let(fundsById::get)
            var coveredAmount = 0.0

            if (fund != null) {
                val paymentAmount = provision.paymentInfo?.paymentAmount ?: 0.0
                val installmentCount =
                    provision.paymentInfo?.scheduler?.repeater
                        ?.computeOccurrences(scheduleStartDate.toLocalDate(), endDate)
                        ?: occurrence

                val totalInstallment = installmentCount * paymentAmount
                coveredAmount = minOf(fund.balance, totalInstallment)
            }

            val total = schedule.amount * occurrence - coveredAmount
            result.add(ForecastSchedule(schedule.title, total))
        }

        return result
    }

    private fun getCurrentBalance(accounts: List<Account>): Double {
        return accounts.filter {
            !listOf(AccountType.SAVING, AccountType.BROKING).contains(it.detail.getType())
        }.sumOf { it.balance }
    }

    private fun getPlanFreezeExpense(scheduleInvoices: List<ScheduleInvoice>, startDate: LocalDate, endDate: LocalDate): Double {
        var total = 0.0
        for (schedule in scheduleInvoices.filter { it.type == ScheduleInvoiceType.FREEZE && it.getFreezeEndDate() > endDate } ) {
            val occurrence = schedule.scheduler.repeater?.computeOccurrences(startDate, endDate) ?: 1
            total += schedule.amount * occurrence
        }

        return total
    }

    companion object {
        data class ForcastBudget(
            val budgetId: UUID,
            val title: String,
            val target: Double,
            val balance: Double,
            val remaining: Double
        )
        suspend fun getBudgetExpense(
            budgets: List<Budget>,
            startDate: LocalDate,
            endDate: LocalDate,
            getBalance: IUseCase<GetBalanceInput, GetBalanceOutput>
        ): List<ForcastBudget> {
            val totals = mutableListOf<ForcastBudget>()

            for (budget in budgets) {
                if (
                    budget.scheduler.upgradeDate(startDate.atStartOfDay()) <= startDate.atStartOfDay() ||
                    budget.isArchived) {
                    continue
                }

                val debutCountDate = if (budget.scheduler.date.toLocalDate() >= startDate) {
                    startDate
                } else {
                    budget.scheduler.date.toLocalDate()
                }

                val spend = getBalance.processDirect(GetBalanceInput(
                    userId = budget.userId,
                    startDate = budget.scheduler.downgradeDate(),
                    endDate = endDate.atStartOfDay(),
                    budgetIds = setOf(budget.id)
                )).spend

                val currentBalance = abs(spend)

                val numberOfDayBudget = ChronoUnit.DAYS.between(debutCountDate, endDate).toDouble()
                val repeater = budget.scheduler.repeater

                val target = if (repeater != null && repeater.interval > 0) {
                    val periodDays = when (repeater.period) {
                        PeriodType.DAY -> 1.0
                        PeriodType.WEEK -> 7.0 * repeater.interval
                        PeriodType.MONTH -> 30.4167 * repeater.interval
                        PeriodType.YEAR -> 365.0 * repeater.interval
                    }

                    budget.target * (numberOfDayBudget / periodDays)
                } else {
                    budget.target
                }

                val remaining = (target - currentBalance).coerceAtLeast(0.0)

                totals.add(ForcastBudget(
                    budgetId = budget.id,
                    title = budget.title,
                    target = target,
                    balance = currentBalance,
                    remaining = remaining
                ))
            }

            return totals
        }
    }
}
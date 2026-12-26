package usecases.analystics

import adapters.IAuthenticateAdapter
import usecases.UseCase
import adapters.dto.QueryFilter
import adapters.dto.QuerySortBy
import adapters.repositories.IRepository
import adapters.repositories.QueryComparator
import adapters.repositories.QueryExtendBuilder
import domain.entities.Account
import domain.entities.FinancePrinciple
import domain.entities.IncomeSource
import domain.entities.Profile
import domain.entities.ScheduleInvoice
import domain.entities.SpendingPeriod
import domain.roundTo
import usecases.analystics.dto.AccountInfoOutput
import usecases.analystics.dto.ComingRevenueOutput
import usecases.analystics.dto.ComingSpendingOutput
import usecases.analystics.dto.GetFinanceProfileOutput
import usecases.analystics.dto.IncomeSourceOutput
import usecases.analystics.dto.PrincipeToFollowOutput
import domain.value_objects.BrokingAccountDetail
import domain.value_objects.BusinessAccountDetail
import domain.value_objects.CheckingAccountDetail
import domain.value_objects.CreditCardAccountDetail
import domain.value_objects.SavingAccountDetail
import java.time.LocalDate
import kotlin.math.abs
import domain.enums.AccountType
import domain.enums.InvoiceType
import domain.enums.WealthIndicatorType
import domain.exceptions.NotFoundException
import usecases.analystics.dto.GetPatrimonySummaryOutput
import usecases.analystics.dto.SpendingPeriodOutput
import usecases.interfaces.IUseCase
import usecases.invoices.dto.GetBalanceInput
import usecases.invoices.dto.GetBalanceOutput
import usecases.profiles.dto.GetProfileOutput
import java.time.YearMonth

class GetFinanceProfile(
    private val accountRepo: IRepository<Account>,
    private val principleRepo: IRepository<FinancePrinciple>,
    private val incomeSourceRepo: IRepository<IncomeSource>,
    private val scheduleInvoiceRepo: IRepository<ScheduleInvoice>,
    private val spendingPeriodRepo: IRepository<SpendingPeriod>,
    private val profileRepo: IRepository<Profile>,
    private val getPatrimonySummary: IUseCase<Unit, GetPatrimonySummaryOutput>,
    private val getBalance: IUseCase<GetBalanceInput, GetBalanceOutput>,
    auth: IAuthenticateAdapter
): UseCase<Unit, GetFinanceProfileOutput>(auth = auth) {
    override suspend fun process(input: Unit): GetFinanceProfileOutput {
        val currentUser = getCurrentUser()

        val accountCondition = QueryExtendBuilder<Account>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
        val accounts = accountRepo.getAll(QueryFilter.queryAll(), accountCondition)

        val principeCondition = QueryExtendBuilder<FinancePrinciple>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
        val principles = principleRepo.getAll(QueryFilter.queryAll(), principeCondition)

        val incomeSourceCondition = QueryExtendBuilder<IncomeSource>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
        val incomes = incomeSourceRepo.getAll(QueryFilter.queryAll(), incomeSourceCondition)

        val spendingPeriodCondition = QueryExtendBuilder<SpendingPeriod>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
        val queryFilterSpPrd = QueryFilter(
            offset = 0,
            limit = 1,
            sortBy = QuerySortBy("endDate", ascending = false)
        )
        val spendingPeriods = spendingPeriodRepo.getAll(queryFilterSpPrd, spendingPeriodCondition)
        val spendingPeriod = spendingPeriods.items.firstOrNull()
        val currentMonth = YearMonth.now()
        val startDate = spendingPeriod?.startDate ?: currentMonth.atDay(1)
        val endDate = spendingPeriod?.endDate ?: currentMonth.atEndOfMonth()

        val scheduleInvoiceCondition = QueryExtendBuilder<ScheduleInvoice>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
            .addCondition("scheduler.date", QueryComparator.GreaterOrEquals, startDate)
            .addCondition("scheduler.date", QueryComparator.LesserOrEquals, endDate)
        val scheduleInvoices = scheduleInvoiceRepo.getAll(QueryFilter.queryAll(), scheduleInvoiceCondition)

        val patrimonies = getPatrimonySummary.processDirect(Unit)

        val profileCondition =  QueryExtendBuilder<Profile>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
        val profile = profileRepo.getAll(QueryFilter.queryAll(), profileCondition).items.firstOrNull()
            ?: throw NotFoundException.SingleEntity(currentUser.id, "profile")

        val balance = getBalance.processDirect(GetBalanceInput(userId = currentUser.id))
        val wealthIndicator = WealthIndicatorType.indicatorFromNetworth(patrimonies.networth, balance.income)
        val percentNetworth = (patrimonies.networth * 100 / balance.income)

        return GetFinanceProfileOutput(
            currentBalanceTotalWithFreeze = accounts.items.sumOf { it.balance },
            currentCreditUtilization = "${computeTotalCreditUtilization(accounts.items)}%",
            accountInfos = formatAccounts(accounts.items),
            principles = formatFinancePrinciple(principles.items),
            comingSpending = formatComingSpend(scheduleInvoices.items),
            comingRevenue = formatComingRevenue(scheduleInvoices.items),
            incomeSources = formaIncomeSource(incomes.items),
            totalNetworth = patrimonies.networth,
            totalAsset = patrimonies.totalAsset,
            totalLiability = patrimonies.totalLiability,
            spendingPeriod = SpendingPeriodOutput(
                startDate = startDate,
                endDate = endDate
            ),
            wealthIndicator = wealthIndicator,
            valueWealthIndicator = percentNetworth.roundTo(2),
            descriptionWealthIndicator = wealthIndicator.description(),
            userProfile = GetProfileOutput(
                id = profile.id,
                maxWishlistAmount = profile.maxWishlistAmount,
                fixSpendPercentage = profile.fixSpendPercentage,
                varialSpendPercentage = profile.varialSpendPercentage,
                savingPercentage = profile.savingPercentage,
                balanceBuffer = profile.balanceBuffer,
                cfoAiAgentId = profile.aiCfoAgentId
            )
        )

    }


    private fun computeTotalCreditUtilization(accounts: List<Account>): Double {
        var total = 0.0

        accounts.filter { it.detail.getType() == AccountType.CREDIT_CARD }.forEach {
            val detail = it.detail as CreditCardAccountDetail
            val utilization = if (detail.creditLimit > 0) {
                ((abs(it.balance) / detail.creditLimit).roundTo(2)) * 100
            } else {
                0.0
            }
            total += utilization
        }

        return total
    }

    private fun formaIncomeSource(incomeSource: List<IncomeSource>): List<IncomeSourceOutput> {
        val incomeSourceOutputs = mutableListOf<IncomeSourceOutput>()

        incomeSource.forEach { incomeSource ->
            incomeSourceOutputs.add(
                IncomeSourceOutput(
                    title = incomeSource.title,
                    type = incomeSource.type.value,
                    grossAmount = incomeSource.annualGrossAmount,
                    estimateNextNetAmount = incomeSource.getEstimateNextNetAmount(),
                    estimatedFutureOccurrences = incomeSource.getEstimateFutureOccurrence(),
                    confidence = incomeSource.reliabilityLevel
                )
            )
        }

        return incomeSourceOutputs
    }

    private fun formatComingRevenue(scheduleInvoices: List<ScheduleInvoice>) : List<ComingRevenueOutput> {
        val comingRevenueOutputs = mutableListOf<ComingRevenueOutput>()

        scheduleInvoices.filter { it.invoiceType == InvoiceType.INCOME }.forEach { scheduleInvoice ->
            comingRevenueOutputs.add(
                ComingRevenueOutput(
                    title = scheduleInvoice.title,
                    amount = scheduleInvoice.amount,
                    dueDate = scheduleInvoice.scheduler.date
                )
            )
        }

        return comingRevenueOutputs
    }


    private fun formatComingSpend(scheduleInvoices: List<ScheduleInvoice>) : List<ComingSpendingOutput> {
        val comingSpendOutputs = mutableListOf<ComingSpendingOutput>()

        scheduleInvoices.filter { it.invoiceType != InvoiceType.INCOME }.forEach { scheduleInvoice ->
            ComingSpendingOutput(
                title = scheduleInvoice.title,
                amount = scheduleInvoice.amount,
                dueDate = scheduleInvoice.scheduler.date
            )
        }

        return comingSpendOutputs
    }

    private fun formatFinancePrinciple(principes: List<FinancePrinciple>) : List<PrincipeToFollowOutput> {
        val financeOutputs = mutableListOf<PrincipeToFollowOutput>()

        principes.forEach { finance ->
            financeOutputs.add(
                PrincipeToFollowOutput(
                    title = finance.name,
                    ruleToFollow = finance.logicRules
                        ?: ("" + "Principe Target: ${finance.targetType}, Strictness: ${finance.strictness} 1 (soft) to 10 (hard)")
                )
            )
        }

        return financeOutputs
    }

    private fun formatAccounts(accounts: List<Account>): List<AccountInfoOutput> {
        val accountOutputs = mutableListOf<AccountInfoOutput>()

        accounts.forEach { account ->
            accountOutputs.add(AccountInfoOutput(
                accountName = account.title,
                accountType = account.detail.getType().value,
                balance = account.balance,
                accountDetailRule = when(account.detail.getType()) {
                    AccountType.CHECKING -> "I desir to have a buffer a ${(account.detail as CheckingAccountDetail).buffer}"
                    AccountType.CREDIT_CARD -> {
                        val now = LocalDate.now()
                        var nextPaymentDate = (account.detail as CreditCardAccountDetail).invoiceDate
                        while (nextPaymentDate.isBefore(now)) {
                            nextPaymentDate = nextPaymentDate.plusMonths(1)
                        }
                        "The Credit Card Limit is a ${(account.detail as CreditCardAccountDetail).creditLimit} the next Payment Invoice is $nextPaymentDate"
                    }
                    AccountType.SAVING -> "I desir to have holy threshold of ${(account.detail as SavingAccountDetail).secureAmount}"
                    AccountType.BUSINESS -> "I desir to have a buffer a ${(account.detail as BusinessAccountDetail).buffer}"
                    AccountType.BROKING -> "type management ${(account.detail as BrokingAccountDetail).managementType} contribution type ${(account.detail as BrokingAccountDetail).contributionType}"
                },
                isLiquidity = when(account.detail.getType()) {
                    AccountType.CHECKING -> true
                    AccountType.CREDIT_CARD -> true
                    else -> false
                }
            ))
        }

        return accountOutputs
    }
}
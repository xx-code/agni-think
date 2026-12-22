package dev.auguste.mcp.controllers

import dev.auguste.mcp.controllers.models.BudgetingRuleAnalyticModel
import dev.auguste.mcp.controllers.models.ForecastSpendingModel
import dev.auguste.mcp.controllers.models.SavingAnalyticModel
import dev.auguste.mcp.controllers.models.SpendByCategoryAnalyticModel
import kotlinx.coroutines.runBlocking
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.stereotype.Component
import usecases.analystics.dto.ForcastSpendingInput
import usecases.analystics.dto.ForcastSpendingOutput
import usecases.analystics.dto.GetAnnualOutlookOutput
import usecases.analystics.dto.GetBudgetingRuleAnalyticInput
import usecases.analystics.dto.GetBudgetingRuleAnalyticOutput
import usecases.analystics.dto.GetFinanceProfileOutput
import usecases.analystics.dto.GetSavingAnalyticInput
import usecases.analystics.dto.GetSavingAnalyticOutput
import usecases.analystics.dto.GetScheduleInvoiceSummaryInput
import usecases.analystics.dto.GetScheduleInvoiceSummaryOutput
import usecases.analystics.dto.GetSpendByCategoryInput
import usecases.analystics.dto.GetSpendByCategoryOutput
import usecases.dto.ListOutput
import usecases.interfaces.IUseCase

@Component
class AnalyticController(
    private val getSpendCategoryAnalytic: IUseCase<GetSpendByCategoryInput, ListOutput<GetSpendByCategoryOutput>>,
    private val getFinanceProfile: IUseCase<Unit, GetFinanceProfileOutput>,
    private val forcastSpending: IUseCase<ForcastSpendingInput, ForcastSpendingOutput>
) {

    @McpTool(
        name = "getFinanceProfile",
        description = "Return a compact financial profile: total balance including frozen money, credit utilization, every account, financial principles to follow, upcoming spending, upcoming revenue and income sources. Use this first for a broad question about the user's financial situation.",
        annotations = McpTool.McpAnnotations(
            title = "Get finance profile",
            readOnlyHint = true,
            destructiveHint = false,
            idempotentHint = true,
            openWorldHint = false,
        ),
    )
    fun getFinanceProfile(): GetFinanceProfileOutput {
        return runBlocking {
            getFinanceProfile.execute(Unit).getOrThrow()
        }
    }

    @McpTool(
        name = "getSpendByCategory",
        description = "Return spending grouped by category over time. Each item contains the category id, title, icon, color and the list of spending amounts per period. Use this to answer questions such as \"where does my money go?\" or to find the biggest spending categories.",
        annotations = McpTool.McpAnnotations(
            title = "Get spending by category",
            readOnlyHint = true,
            destructiveHint = false,
            idempotentHint = true,
            openWorldHint = false,
        ),
    )
    fun getSpendByCategory(
        @McpToolParam(description = "Analysis options: time period, number of periods, start date and pagination.")
        input: SpendByCategoryAnalyticModel,
    ): ListOutput<GetSpendByCategoryOutput> {
        return runBlocking {
            getSpendCategoryAnalytic.execute(input.toDomain()).getOrThrow()
        }
    }

    @McpTool(
        name = "forecastSpending",
        description = "Forecast the financial situation between two dates. It combines account balances, scheduled invoices, budgets and the target saving rate, then reports the remaining amount and whether optional purchases (wantItems) can be approved. Use this for questions such as \"can I afford this purchase?\" or \"how much will I have left next month?\".",
        annotations = McpTool.McpAnnotations(
            title = "Forecast spending",
            readOnlyHint = true,
            destructiveHint = false,
            idempotentHint = true,
            openWorldHint = false,
        ),
    )
    fun forecastSpending(
        @McpToolParam(description = "Forecast options: date range, optional purchases, extra saving income, limits and saving rate.")
        input: ForecastSpendingModel,
    ): ForcastSpendingOutput {
        return runBlocking { forcastSpending.execute(input.toDomain()).getOrThrow() }
    }
}

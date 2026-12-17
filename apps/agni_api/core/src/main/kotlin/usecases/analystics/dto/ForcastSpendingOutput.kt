package usecases.analystics.dto

data class ForcastItemOutput(
    val description: String,
    val amount: Double
)

data class ForcastSpendingOutput(
    val currentBalance: Double,
    val remainAmount: Double,
    val totalExpectedIncome: Double,
    val totalExpectedExpense: Double,
    val expectedIncome: Double,
    val expectedFixExpense: Double,
    val expectedVariableExpense: Double,
    val expectedPlanFreezeExpense: Double,
    val expectedBudgetExpense: Double,
    val expectedSaving: Double,
    val expectedContribution: Double,
    val incomes: List<ForcastItemOutput>,
    val fixExpenses: List<ForcastItemOutput>,
    val variableExpenses: List<ForcastItemOutput>,
    val freezeExpenses: List<ForcastItemOutput>,
    val contributions: List<ForcastItemOutput>,
    val budgetExpenses: List<ForcastItemOutput>
)
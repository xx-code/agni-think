import type { GetBudgetResponse } from "~/types/api/budget"
import type { BudgetType } from "~/types/ui/budget"
import { getPalette, withPaletteAlpha } from "~/utils/palette"

export const formatBudgetDataForChart = (budgets?: BudgetType[]) => {

    let labels: string[] = [] 
    const data: number[]= []
    const reactiveColor: string[] = []
    if (budgets){
        const primary = getPalette().primary
        labels = budgets.map(budget => budget.title + " - " + ((budget.currentBalance/budget.target)* 100).toFixed(1) + "%")
        budgets.forEach(budget => {
            data.push(budget.target)
            const alpha = budget.currentBalance/budget.target
            reactiveColor.push(withPaletteAlpha(primary, alpha))
        })
    }

    return {
        labels: labels,
        datasets: [{
            label: 'Budgets',
            data: data,
            backgroundColor: reactiveColor,
        }]
    }
}
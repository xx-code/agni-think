import type { ListResponse } from "~/types/api";
import type { GetSpendingPeriodResponse } from "~/types/api/spending-period";
import type { List } from "~/types/ui";
import type { SpendingPeriod } from "~/types/ui/spending-period";

export function toSpendingPeriod(data: GetSpendingPeriodResponse): SpendingPeriod {
    return {
        ...data,
        startDate: new Date(data.startDate),
        endDate: new Date(data.endDate)
    }
}


export function toListSpendingPeriods(data: ListResponse<GetSpendingPeriodResponse>): List<SpendingPeriod> {
    return {
        items: data.items.map(i => toSpendingPeriod(i)),
        total: data.total
    }
}

package usecases.analystics

import adapters.IAuthenticateAdapter
import usecases.UseCase
import adapters.dto.QueryFilter
import adapters.repositories.IRepository
import adapters.repositories.QueryComparator
import adapters.repositories.QueryExtendBuilder
import domain.SAVING_CATEGORY_ID
import domain.entities.ScheduleInvoice
import domain.exceptions.ValidationException
import usecases.analystics.dto.GetScheduleInvoiceSummaryInput
import usecases.analystics.dto.GetScheduleInvoiceSummaryOutput
class GetScheduleInvoiceSummary(
    private val scheduleInvoiceRepo: IRepository<ScheduleInvoice>,
    auth: IAuthenticateAdapter
): UseCase<GetScheduleInvoiceSummaryInput, GetScheduleInvoiceSummaryOutput>(auth = auth) {
    override suspend fun process(input: GetScheduleInvoiceSummaryInput): GetScheduleInvoiceSummaryOutput {
        val currentUser = getCurrentUser()
        val condition = QueryExtendBuilder<ScheduleInvoice>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)

        if (input.startDate != null && input.endDate != null && input.startDate >= input.endDate)
            throw ValidationException.SchedulerInvoiceTotalStartDateMustBeLessOfEndDate()

        if (input.startDate != null)
            condition.addCondition("scheduler.date", QueryComparator.GreaterOrEquals, input.startDate)

        if (input.endDate != null)
            condition.addCondition("scheduler.date", QueryComparator.LesserOrEquals, input.endDate)

        if (input.types.isNotEmpty())
            condition.addCondition("type", QueryComparator.In, input.types)

        condition.addCondition("isPause", QueryComparator.Equal, false)

        val scheduleInvoices = scheduleInvoiceRepo.getAll(QueryFilter.queryAll(), condition)

        return GetScheduleInvoiceSummaryOutput(
            totalPlan = scheduleInvoices.items.size,
            totalAmount = scheduleInvoices.items.sumOf { it.amount }
        )
    }
}
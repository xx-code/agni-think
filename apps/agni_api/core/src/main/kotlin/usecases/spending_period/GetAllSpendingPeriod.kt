package usecases.spending_period

import usecases.UseCase
import adapters.IAuthenticateAdapter
import adapters.repositories.IRepository
import adapters.repositories.QueryExtendBuilder
import adapters.repositories.QueryComparator
import domain.entities.SpendingPeriod
import usecases.dto.ListOutput
import usecases.spending_period.dto.GetAllSpendingPeriodInput
import usecases.spending_period.dto.GetSpendingPeriodOutput

class GetAllSpendingPeriod(
    private val spendingPeriodRepo: IRepository<SpendingPeriod>,
    auth: IAuthenticateAdapter
): UseCase<GetAllSpendingPeriodInput, ListOutput<GetSpendingPeriodOutput>>(auth = auth) {
    override suspend fun process(input: GetAllSpendingPeriodInput): ListOutput<GetSpendingPeriodOutput> {
        val currentUser = getCurrentUser()
        val condition = QueryExtendBuilder<SpendingPeriod>()
            .addCondition("userId", QueryComparator.Equal, currentUser.id)
            .addCondition("spendingPeriodTemplateId", QueryComparator.Equal, input.spendingPeriodTemplateId)
            .addCondition("state", QueryComparator.Equal, input.state?.value)
//            .addCondition("startDate", QueryComparator.Equal, input.startDate)
//            .addCondition("endDate", QueryComparator.Equal, input.endDate)


        val spendingPeriods = spendingPeriodRepo.getAll(input.queryFilter, condition)

        return ListOutput(
            items = spendingPeriods.items.map {
                GetSpendingPeriodOutput(
                    id = it.id,
                    spendingPeriodTemplateId = it.spendingPeriodTemplateId,
                    startDate = it.startDate,
                    endDate = it.endDate
                )
            },
            total = spendingPeriods.total
        )
    }
}

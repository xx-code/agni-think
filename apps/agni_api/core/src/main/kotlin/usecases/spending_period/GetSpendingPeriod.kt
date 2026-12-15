package usecases.spending_period

import usecases.UseCase
import adapters.IAuthenticateAdapter
import adapters.repositories.IRepository
import domain.exceptions.NotFoundException
import domain.entities.SpendingPeriod
import usecases.spending_period.dto.GetSpendingPeriodOutput
import java.util.UUID

class GetSpendingPeriod(
    private val spendingPeriodRepo: IRepository<SpendingPeriod>,
    auth: IAuthenticateAdapter
): UseCase<UUID, GetSpendingPeriodOutput>(auth = auth) {
    override suspend fun process(input: UUID): GetSpendingPeriodOutput {
        val spendPeriod = spendingPeriodRepo.get(input) ?: throw NotFoundException.SingleEntity(input, "spending_period")

        return GetSpendingPeriodOutput(
            id = spendPeriod.id,
            spendingPeriodTemplateId = spendPeriod.spendingPeriodTemplateId,
            startDate = spendPeriod.startDate,
            endDate = spendPeriod.endDate
        )
    }
}

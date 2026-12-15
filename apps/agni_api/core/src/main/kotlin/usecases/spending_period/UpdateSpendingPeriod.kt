package usecases.spending_period

import usecases.UseCase
import adapters.IAuthenticateAdapter
import adapters.repositories.IRepository
import domain.entities.Budget
import domain.entities.ScheduleInvoice
import domain.exceptions.NotFoundException
import domain.entities.SpendingPeriod
import domain.entities.SpendingPeriodTemplate
import domain.enums.InvoiceType
import domain.exceptions.ValidationException
import domain.value_objects.Scheduler
import usecases.spending_period.dto.UpdateSpendingPeriodInput

class UpdateSpendingPeriod(
    private val spendingPeriodRepo: IRepository<SpendingPeriod>,
    private val spendingPeriodTemplateRepo: IRepository<SpendingPeriodTemplate>,
    auth: IAuthenticateAdapter
): UseCase<UpdateSpendingPeriodInput, Unit>(auth = auth) {
    override suspend fun process(input: UpdateSpendingPeriodInput) {
        val spendPeriod = spendingPeriodRepo.get(input.id) ?: throw NotFoundException.SingleEntity(input.id, "spending_period")

        if (input.spendingPeriodTemplateId != null && input.spendingPeriodTemplateId != spendPeriod.spendingPeriodTemplateId) {
            val spendPeriodTemp = spendingPeriodTemplateRepo.get(input.id) ?: throw NotFoundException.SingleEntity(input.id, "spending_period_template")

            val scheduler = Scheduler(
                spendPeriodTemp.startDate.atStartOfDay(),
                spendPeriodTemp.recurrence
            )

            spendPeriod.spendingPeriodTemplateId = input.spendingPeriodTemplateId
            spendPeriod.startDate = scheduler.date.toLocalDate()
            spendPeriod.endDate = scheduler.upgradeDate().toLocalDate()

            if (spendPeriod.hasChanged())
                spendingPeriodRepo.update(spendPeriod)
        }
    }
}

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
import usecases.dto.CreatedOutput
import usecases.spending_period.dto.CreateSpendingPeriodInput
import domain.value_objects.Scheduler
import domain.value_objects.SnapshotForcastSpendingPeriod
import domain.value_objects.SpendingPeriodItem
import kotlin.collections.map

class CreateSpendingPeriod(
    private val spendingPeriodRepo: IRepository<SpendingPeriod>,
    private val spendingPeriodTemplateRepo: IRepository<SpendingPeriodTemplate>,
    auth: IAuthenticateAdapter
): UseCase<CreateSpendingPeriodInput, CreatedOutput>(auth = auth) {
    override suspend fun process(input: CreateSpendingPeriodInput): CreatedOutput {
        val template = spendingPeriodTemplateRepo.get(input.spendingPeriodTemplateId) ?: throw NotFoundException.SingleEntity(input.spendingPeriodTemplateId, "spending_period_template")

        val scheduler = Scheduler(
            template.startDate.atStartOfDay(),
            template.recurrence
        )

        val newSpendingPeriod = SpendingPeriod(
            userId = template.userId,
            spendingPeriodTemplateId = input.spendingPeriodTemplateId,
            startDate = template.startDate,
            endDate = scheduler.upgradeDate().toLocalDate(),
        )

        spendingPeriodRepo.create(newSpendingPeriod)

        return CreatedOutput(newSpendingPeriod.id)
    }
}

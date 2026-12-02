package usecases.budgets

import adapters.IAuthenticateAdapter
import usecases.UseCase
import adapters.repositories.IRepository
import domain.entities.Budget
import domain.exceptions.AlreadyExistException
import domain.exceptions.NotFoundException
import usecases.budgets.dto.UpdateBudgetInput
import domain.value_objects.Scheduler
import domain.value_objects.SchedulerRecurrence

class UpdateBudget(
    private val budgetRepo: IRepository<Budget>,
    auth: IAuthenticateAdapter
): UseCase<UpdateBudgetInput, Unit>(auth = auth) {
    override suspend fun process(input: UpdateBudgetInput) {
        val budget = budgetRepo.get(input.id) ?: throw NotFoundException.SingleEntity(input.id, "budget")

        if (input.title != null) {
            if (input.title != budget.title && budgetRepo.existsByName(input.title))
                throw AlreadyExistException.EntitiesByField(mapOf("name" to input.title), "budget")

            budget.title = input.title
        }

        if (input.target != null) {
            budget.target = input.target
        }

        if (input.schedule != null) {
            budget.scheduler = Scheduler(
                input.schedule.dueDate,
                repeater = input.schedule.repeater?.let {
                    SchedulerRecurrence(
                        period = it.period,
                        interval = it.interval
                    )
                }
            )
        }

        if (input.archive != null) {
            budget.isArchived = input.archive
        }

        if (budget.hasChanged())
            budgetRepo.update(budget)
    }
}
package usecases.patrimonies

import adapters.IAuthenticateAdapter
import adapters.repositories.IRepository
import adapters.repositories.IUnitOfWork
import domain.entities.Account
import domain.entities.Patrimony
import domain.entities.PatrimonySnapshot
import domain.entities.User
import domain.enums.PatrimonySnapshotStatusType
import usecases.dto.CreatedOutput
import domain.exceptions.AlreadyExistException
import domain.exceptions.NotFoundException
import usecases.UseCase
import usecases.patrimonies.dto.CreatePatrimonyInput
import java.time.LocalDate
import java.time.LocalDateTime

class CreatePatrimony(
    private val patrimonyRepo: IRepository<Patrimony>,
    private val accountRepo: IRepository<Account>,
    private val snapshotRepo: IRepository<PatrimonySnapshot>,
    unitOfWork: IUnitOfWork,
    auth: IAuthenticateAdapter): UseCase<CreatePatrimonyInput, CreatedOutput>(unitOfWork = unitOfWork, auth = auth) {

    override suspend fun process(input: CreatePatrimonyInput): CreatedOutput {
        val currentUser = getCurrentUser()

        if (patrimonyRepo.existsByName(input.title))
            throw AlreadyExistException.EntitiesByField(mapOf("name" to input.title), "patrimony")

        if (input.accountIds.isNotEmpty())
            if (this.accountRepo.getManyByIds(input.accountIds).size != input.accountIds.size)
                throw NotFoundException.EntitiesByOtherField(mapOf("ids" to input.accountIds.joinToString()), "account")

        val newPatrimony = Patrimony(
            userId = currentUser.id,
            title = input.title,
            amount = input.amount,
            accountIds = input.accountIds.toMutableSet(),
            type = input.type
        )

        patrimonyRepo.create(newPatrimony)

        if (newPatrimony.amount > 0) {
            val firstSnapShot = PatrimonySnapshot(
                patrimonyId = newPatrimony.id,
                currentBalanceObserved = newPatrimony.amount,
                date = LocalDate.now(),
                status = PatrimonySnapshotStatusType.COMPLETED
            )

            snapshotRepo.create(firstSnapShot)
        }

        return CreatedOutput(newPatrimony.id)
    }
}
package domain.entities

import domain.enums.FundType
import domain.exceptions.ValidationException

import domain.enums.InvoiceType
import domain.enums.ScheduleInvoiceModuleLinkerType
import domain.enums.ScheduleInvoiceType
import domain.value_objects.ScheduleInvoiceModuleLinker
import domain.value_objects.Scheduler
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

class ScheduleInvoice(
    id: UUID = UUID.randomUUID(),
    val userId: UUID,
    title: String,
    accountId: UUID,
    type: ScheduleInvoiceType,
    amount: Double,
    scheduler: Scheduler,
    categoryId: UUID,
    invoiceType: InvoiceType,
    moduleLinker: ScheduleInvoiceModuleLinker?,
    freezeScheduler: Scheduler?,
    isPause: Boolean = false,
    tagIds: MutableSet<UUID> = mutableSetOf(),
    endDate: LocalDateTime? = null,
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
): Entity(id = id, createdAt = createdAt, updatedAt = updatedAt) {

    var title: String by cleanObservable(title, this)

    var accountId: UUID by cleanObservable(accountId, this)

    var type by cleanObservable(type, this)

    var amount: Double by cleanObservable(amount, this, {
        it > 0.0
    }) {
        ValidationException.SchedulerInvoiceAmountShouldGreaterThanZero(it)
    }

    var scheduler: Scheduler by cleanObservable(scheduler, this)

    var categoryId: UUID by cleanObservable(categoryId, this)

    var isPause: Boolean by cleanObservable(isPause, this)

    var tagIds: MutableSet<UUID> by cleanObservable(tagIds, this)

    var endDate by cleanObservable(endDate, this)

    var freezeScheduler: Scheduler? by cleanObservable(freezeScheduler, this, {
        it != null && this.type == ScheduleInvoiceType.FREEZE
    }) {
        ValidationException.ScheduleFreezeInvoiceMustHaveAScheduler()
    }

    var moduleLinker by cleanObservable(moduleLinker, this, {
        this.type != ScheduleInvoiceType.SAVING || (it != null && it.module == ScheduleInvoiceModuleLinkerType.FUND)
    }, {
        ValidationException.ScheduleSavingInvoiceMustHaveFundId()
    })

    var invoiceType by cleanObservable(invoiceType, this)

    fun getFreezeEndDate(): LocalDate {
        if (type != ScheduleInvoiceType.FREEZE)
            throw ValidationException.ScheduleFreezeInvoiceMustHaveAScheduler()

        if (freezeScheduler == null)
            throw ValidationException.ScheduleFreezeInvoiceMustHaveAScheduler()

        return freezeScheduler!!.date.toLocalDate()
    }

    fun isContextEditable(): Boolean = moduleLinker != null
}
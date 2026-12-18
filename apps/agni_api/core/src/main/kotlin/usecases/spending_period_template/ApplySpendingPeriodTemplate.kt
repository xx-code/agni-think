package usecases.spending_period_template

import usecases.interfaces.IUseCase

import adapters.dto.QueryFilter
import adapters.events.EventType
import adapters.events.IEventRegister
import adapters.events.contents.NotificationEventContent
import adapters.events.contents.NotificationType
import adapters.repositories.IRepository
import adapters.repositories.IUnitOfWork
import adapters.repositories.QueryExtendBuilder
import adapters.repositories.QueryComparator
import domain.entities.AuditLog
import domain.entities.Notification
import domain.entities.SpendingPeriod
import domain.entities.SpendingPeriodTemplate
import domain.enums.AuditLogActionType
import usecases.dto.BackgroundTaskOut
import domain.value_objects.Scheduler
import domain.value_objects.SchedulerRecurrence
import usecases.UseCase
import java.time.LocalDate

class ApplySpendingPeriodTemplate(
    private val spendingPeriodTemplateRepo: IRepository<SpendingPeriodTemplate>,
    private val spendingPeriodRepo: IRepository<SpendingPeriod>,
    private val auditLogRepo: IRepository<AuditLog>,
    private val eventRegister: IEventRegister,
    unitOfWork: IUnitOfWork,
): UseCase<Unit, BackgroundTaskOut>(unitOfWork) {
    override suspend fun process(input: Unit): BackgroundTaskOut {
        try {
            val condition = QueryExtendBuilder<SpendingPeriodTemplate>()
                .addCondition("isActive", QueryComparator.Equal, true)
            val spendingPeriodTemps = spendingPeriodTemplateRepo.getAll(QueryFilter.queryAll(), condition)

            for (spendingPeriodTemp in spendingPeriodTemps.items.filter { it.checkIsActive() }) {
                if (spendingPeriodTemp.startDate <= LocalDate.now()) {
                    val scheduler = Scheduler(
                        date = spendingPeriodTemp.startDate.atStartOfDay(),
                        repeater = SchedulerRecurrence(
                            period = spendingPeriodTemp.recurrence.period,
                            interval = spendingPeriodTemp.recurrence.interval
                        )
                    )

                    val updateDate = scheduler.upgradeDate().toLocalDate()

                    spendingPeriodRepo.create(SpendingPeriod(
                        userId = spendingPeriodTemp.userId,
                        spendingPeriodTemplateId = spendingPeriodTemp.id,
                        startDate = spendingPeriodTemp.startDate,
                        endDate = updateDate
                    ))

                    spendingPeriodTemp.startDate = updateDate
                    spendingPeriodTemplateRepo.update(spendingPeriodTemp)

                    auditLogRepo.create(AuditLog(
                        module = "SPENDING_PERIOD_TEMPLATE",
                        description = "New period start ${spendingPeriodTemp.startDate} - $updateDate",
                        userId = spendingPeriodTemp.userId,
                        action = AuditLogActionType.CREATE,
                    ))

                    eventRegister.notify(
                        EventType.NOTIFICATION, NotificationEventContent(
                            "Periode de depense",
                            "Debut de period de depense de ${scheduler.date} - ${scheduler.upgradeDate()}",
                            type = NotificationType.Success,
                            userId = spendingPeriodTemp.userId,
                        )
                    )
                }
            }

            return BackgroundTaskOut("Spending Period Template Complete")
        } catch (error: Throwable) {
            this.eventRegister.notify(
                EventType.NOTIFICATION, NotificationEventContent(
                    "Spending Period Factory Error",
                    "Error while applying schedule in voice ${error.message}",
                    type = NotificationType.Error,
                    userId = Notification.SYSTEM_USER_ID,
                )
            )

            return BackgroundTaskOut(error.localizedMessage)
        }
    }
}
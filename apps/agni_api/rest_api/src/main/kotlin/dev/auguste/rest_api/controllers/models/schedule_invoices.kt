package dev.auguste.rest_api.controllers.models

import adapters.dto.ScheduleRepeaterInput
import domain.enums.InvoiceType
import domain.enums.PeriodType
import domain.enums.ScheduleInvoiceType
import usecases.schedule_Invoices.dto.CreateScheduleInvoiceInput
import usecases.schedule_Invoices.dto.SchedulerInvoiceInput
import usecases.schedule_Invoices.dto.UpdateScheduleInvoiceInput
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.NotNull
import java.time.LocalDateTime
import java.util.UUID

data class ApiScheduleInvoiceModel(
    @field:NotNull("Due date must be null or empty")
    val dueDate: LocalDateTime,
    val repeater: ApiScheduleRepeaterModel? = null,
)

data class ApiCreateScheduleInvoiceModel(
    @field:NotEmpty("name must not be empty")
    val name: String,
    @field:NotNull("accountId must not be null or empty")
    val accountId: UUID,
    @field:Min(0, "amount must be positive")
    val amount: Double,
    @field:NotEmpty( "description must not be empty")
    val description: String,
    val type: String,
    val categoryId: UUID?,
    val tagIds: Set<UUID>,
    val invoiceType: String?,
    @field:NotNull("schedule must be defined")
    val schedule: ApiScheduleInvoiceModel,
    val freezeSchedule: ApiScheduleInvoiceModel?,
    val endDate: LocalDateTime?,
)

data class ApiUpdateScheduleInvoiceModel(
    val name: String?,
    val amount: Double?,
    val accountId: UUID?,
    val description: String?,
    val categoryId: UUID?,
    val tagIds: Set<UUID>,
    val invoiceType: String?,
    val type: String?,
    val isPause: Boolean?,
    val schedule: ApiScheduleInvoiceModel?,
    val freezeSchedule : ApiScheduleInvoiceModel?,
    val endDate: LocalDateTime?
)

data class ApiQueryScheduleInvoice(
    val types: Set<String>? = emptySet(),
)

fun mapApiCreateScheduleInvoice(model: ApiCreateScheduleInvoiceModel): CreateScheduleInvoiceInput {
    return CreateScheduleInvoiceInput(
        accountId = model.accountId,
        amount = model.amount,
        description = model.description,
        type = ScheduleInvoiceType.fromString(model.type),
        categoryId = model.categoryId,
        tagIds = model.tagIds,
        invoiceType = model.invoiceType?.let {
            InvoiceType.fromString(it)
       },
        schedule = SchedulerInvoiceInput(
            dueDate = model.schedule.dueDate,
            repeater = model.schedule.repeater?.let {
                ScheduleRepeaterInput(
                    period = PeriodType.fromString(model.schedule.repeater.period),
                    interval = model.schedule.repeater.interval
                )
            }
        ),
        freezeSchedule = model.freezeSchedule?.let {
            SchedulerInvoiceInput(
                dueDate = it.dueDate,
                repeater = it.repeater?.let { rep ->
                    ScheduleRepeaterInput(
                        period = PeriodType.fromString(rep.period),
                        interval = rep.interval
                    )
                }
            )
        },
        endDate = model.endDate,
    )
}

fun mapApiUpdateScheduleInvoice(id: UUID, model: ApiUpdateScheduleInvoiceModel): UpdateScheduleInvoiceInput {
    return UpdateScheduleInvoiceInput(
        id = id,
        name = model.name,
        accountId = model.accountId,
        amount = model.amount,
        categoryId = model.categoryId,
        tagIds = model.tagIds,
        invoiceType = model.invoiceType?.let { InvoiceType.fromString(it) },
        type = model.type?.let { ScheduleInvoiceType.fromString(it) },
        isPause = model.isPause,
        schedule = model.schedule?.let {
            SchedulerInvoiceInput(
                dueDate = model.schedule.dueDate,
                repeater = model.schedule.repeater?.let {
                    ScheduleRepeaterInput(
                        period = PeriodType.fromString(model.schedule.repeater.period) ,
                        interval = model.schedule.repeater.interval
                    )
                }
            )
        },
        freezeSchedule = model.freezeSchedule?.let {
            SchedulerInvoiceInput(
                dueDate = it.dueDate,
                repeater = it.repeater?.let { rep ->
                    ScheduleRepeaterInput(
                        period = PeriodType.fromString(rep.period),
                        interval = rep.interval
                    )
                }
            )
        },
        endDate = model.endDate,
    )
}
package dev.auguste.rest_api.controllers.models

import domain.enums.SpendingPeriodStateType
import usecases.spending_period.dto.CreateSpendingPeriodInput
import usecases.spending_period.dto.SpendingPeriodItemInput
import usecases.spending_period.dto.UpdateSpendingPeriodInput
import jakarta.validation.Valid
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import java.time.LocalDate
import java.util.UUID


data class ApiCreateSpendingPeriodModel(
    @field:NotNull("Spending period template id must be defined")
    val spendingPeriodTemplateId: UUID,
)

data class ApiUpdateSpendingPeriodModel(
    val spendingPeriodTemplateId: UUID?,
)

fun mapApiCreateSpendingPeriodToSpendingPeriod(request: ApiCreateSpendingPeriodModel): CreateSpendingPeriodInput {
    return CreateSpendingPeriodInput(
        spendingPeriodTemplateId = request.spendingPeriodTemplateId,
    )
}

fun mapApiUpdateSpendingPeriodToSpendingPeriod(id: UUID, request: ApiUpdateSpendingPeriodModel): UpdateSpendingPeriodInput {
    return UpdateSpendingPeriodInput(
        id = id,
        spendingPeriodTemplateId = request.spendingPeriodTemplateId,
    )
}

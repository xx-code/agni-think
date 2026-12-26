package dev.auguste.rest_api.controllers.models

import usecases.profiles.dto.CreateProfileInput
import usecases.profiles.dto.UpdateProfileInput
import jakarta.validation.constraints.Min
import java.util.UUID

data class ApiCreateProfileModel(
    @field:Min(0,"Max wishList amount should be greater or equal to 0")
    val maxWishlistAmount: Double,

    @field:Min(0,"Fix percentage should be greater or equal to 0")
    val fixSpendPercentage: Double,

    @field:Min(0,"variable percentage should be greater or equal to 0")
    val varialSpendPercentage: Double,

    @field:Min(0,"variable percentage should be greater or equal to 0")
    val savingPercentage: Double,

    @field:Min(0,"variable percentage should be greater or equal to 0")
    val balanceBuffer: Double
)

data class ApiUpdateProfileModel(
    @field:Min(0,"Max wishList amount should be greater or equal to 0")
    val maxWishlistAmount: Double?,

    @field:Min(0,"Fix percentage should be greater or equal to 0")
    val fixSpendPercentage: Double?,

    @field:Min(0,"variable percentage should be greater or equal to 0")
    val varialSpendPercentage: Double?,

    @field:Min(0,"variable percentage should be greater or equal to 0")
    val savingPercentage: Double?,

    @field:Min(0,"variable percentage should be greater or equal to 0")
    val balanceBuffer: Double?,

    val aiCfoAgentId: String?
)

fun mapApiCreateProfileToCreateProfile(input: ApiCreateProfileModel) : CreateProfileInput {
    return CreateProfileInput(
        maxWishlistAmount = input.maxWishlistAmount,
        fixSpendPercentage = input.fixSpendPercentage,
        varialSpendPercentage = input.varialSpendPercentage,
        savingPercentage = input.savingPercentage,
        balanceBuffer = input.balanceBuffer
    )
}

fun mapApiUpdateProfileToUpdateProfile(id: UUID, input: ApiUpdateProfileModel) : UpdateProfileInput {

    return UpdateProfileInput(
        id = id,
        maxWishlistAmount = input.maxWishlistAmount,
        fixSpendPercentage = input.fixSpendPercentage,
        varialSpendPercentage = input.varialSpendPercentage,
        savingPercentage = input.savingPercentage,
        balanceBuffer = input.balanceBuffer,
        aiCfoAgentId = input.aiCfoAgentId
    )
}
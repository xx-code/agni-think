package dev.auguste.rest_api.controllers.models

import usecases.bank_registers.dto.AccountLinkerInput
import usecases.bank_registers.dto.AccountLinkerOutput
import usecases.bank_registers.dto.CreateBankRegisterInput
import usecases.bank_registers.dto.GetBankRegisterOutput
import usecases.bank_registers.dto.UpdateBankRegisterInput
import jakarta.validation.constraints.NotEmpty
import java.util.UUID

data class PlaidExchangePublicTokenResponse(
    val publicToken: String,
)

data class PlaidAccessCodeRequest(
    val publicToken: String,
)

data class PlaidUpdateBankLinkerRequest(
    val accessCode: String
)

data class PlaidAccessCodeResponse(
    val accessCode: String,
)

data class ApiAccountLinkerModel(
    val accountId: UUID? = null,
    val bankName: String,
    val bankAccountId: String
)

data class ApiCreateBankRegisterModel(
    @field:NotEmpty("Institution ID must not be empty")
    val institutionId: String,
    @field:NotEmpty("Access Code must not be empty")
    val accessCode: String,
    @field:NotEmpty("Title must not be empty")
    val title: String,
    val accounts: List<ApiAccountLinkerModel>
)

data class ApiUpdateBankRegisterModel(
    val title: String?=null,
    val accessCode: String? = null,
    val cursor: String? = null,
    val accounts: List<ApiAccountLinkerModel>? = null
)

data class ApiSecureBankRegisterOutput(
    val id: UUID,
    val title: String,
    val status: String,
    val accounts: List<AccountLinkerOutput>
)

fun mapBankRegisterToSecure(bankRegister: GetBankRegisterOutput): ApiSecureBankRegisterOutput {
    return ApiSecureBankRegisterOutput(
        id = bankRegister.id,
        title = bankRegister.title,
        status = bankRegister.status,
        accounts = bankRegister.accounts
    )
}

fun mapApiCreateBankRegister(model: ApiCreateBankRegisterModel): CreateBankRegisterInput{
    return CreateBankRegisterInput(
        institutionId = model.institutionId,
        accessCode = model.accessCode,
        title = model.title,
        accounts = model.accounts.map {
            AccountLinkerInput(
                it.accountId,
                it.bankName,
                it.bankAccountId
            )
        }
    )
}

fun mapApiUpdateBankRegister(id: UUID, model: ApiUpdateBankRegisterModel): UpdateBankRegisterInput {
    return UpdateBankRegisterInput(
        bankRegisterId = id,
        title = model.title,
        accessCode = model.accessCode,
        cursor = model.cursor,
        accounts = model.accounts?.map {
            AccountLinkerInput(
                it.accountId,
                it.bankName,
                it.bankAccountId
            )
        }
    )
}

package dev.auguste.rest_api.controllers.models

import domain.enums.AccountType
import domain.enums.ContributionAccountType
import domain.enums.ManagementAccountType
import domain.interfaces.IAccountDetail
import usecases.accounts.dto.CreateAccountInput
import usecases.accounts.dto.UpdateAccountInput
import domain.value_objects.BrokingAccountDetail
import domain.value_objects.BusinessAccountDetail
import domain.value_objects.CheckingAccountDetail
import domain.value_objects.CreditCardAccountDetail
import domain.value_objects.SavingAccountDetail
import jakarta.validation.constraints.Min
import org.apache.coyote.BadRequestException
import java.time.LocalDate
import java.util.UUID


data class ApiAccountDetailModel(
    @field:Min(0, message = "Credit limit must be positive")
    val creditLimit: Double?,

    val contributionType: String?,
    val managementAccountType: String?,

    @field:Min(value = 0, message = "Buffer must be positive")
    val buffer: Double?,

    @field:Min(value = 0, message = "Secure amount must be positive")
    val secureAmount: Double?,
    val invoiceDate: LocalDate?
)

data class ApiCreateAccountModel(
    val title: String,
    val type: String,
    val currencyId: UUID?,
    val color: String,
    val detail: ApiAccountDetailModel
)

data class ApiUpdateAccountModel(
    val title: String? = null,
    val type: String? = null,
    val currencyId: UUID? = null,
    val color: String? = null,
    val detail: ApiAccountDetailModel? = null,
)

data class ApiQueryAccount(
    val withDetail: Boolean = false,
    val types: Set<String>? = emptySet(),
)

fun mapAccountDetail(type: String, model: ApiAccountDetailModel) : IAccountDetail {
    return when(AccountType.fromString(type)) {
        AccountType.CHECKING -> {
            val buffer = model.buffer ?: 0.0

            CheckingAccountDetail(buffer)
        }

        AccountType.CREDIT_CARD -> {
            val creditLimit  = model.creditLimit ?: 0.0
            val invoiceDate  = model.invoiceDate ?: LocalDate.now()

            CreditCardAccountDetail(creditLimit = creditLimit, invoiceDate = invoiceDate)
        }

        AccountType.SAVING -> {
            val secureAmount  = model.secureAmount ?: 0.0

            SavingAccountDetail(secureAmount = secureAmount)
        }

        AccountType.BROKING -> {
            if (model.managementAccountType == null || model.contributionType == null)
                throw BadRequestException("Management account et contribution type type must define.")
            BrokingAccountDetail(
                ManagementAccountType.fromString(model.managementAccountType),
                ContributionAccountType.fromString(model.contributionType) )
        }
        AccountType.BUSINESS -> {
            BusinessAccountDetail(0.0)
        }
    }
}

fun mapApiUpdateModel(id: UUID, model: ApiUpdateAccountModel): UpdateAccountInput {
    return UpdateAccountInput(
        id = id,
        title = model.title ,
        color = model.color ,
        detail = if (model.type != null && model.detail != null)
            mapAccountDetail(model.type, model.detail)
        else null
    )
}

fun mapApiCreateAccountModel(model: ApiCreateAccountModel): CreateAccountInput {
    return CreateAccountInput(
        title = model.title,
        initBalance = 0.0,
        currencyId = model.currencyId,
        color = model.color,
        detail = mapAccountDetail(model.type, model.detail)
    )
}

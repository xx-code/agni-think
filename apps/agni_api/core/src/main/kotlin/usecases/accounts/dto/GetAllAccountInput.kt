package usecases.accounts.dto

import adapters.dto.QueryFilter
import domain.enums.AccountType
import java.util.UUID

data class GetAllAccountInput(
    val queryFilter: QueryFilter,
    val types: Set<AccountType> = emptySet()
)

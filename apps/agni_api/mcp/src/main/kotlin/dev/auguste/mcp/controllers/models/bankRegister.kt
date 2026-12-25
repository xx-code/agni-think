package dev.auguste.mcp.controllers.models

import org.springframework.ai.mcp.annotation.McpToolParam
import usecases.bank_registers.dto.GetAllBankRegisterInput
import java.util.UUID

data class BankRegisterSearchModel(
    @field:McpToolParam(
        description = "Pagination and sorting options. Omit this field to get the first 15 bank connections. Set queryAll to true to retrieve every matching connection.",
        required = true,
    )
    val page: PageQueryModel = PageQueryModel(),
) {
    fun toDomain(): GetAllBankRegisterInput {
        return GetAllBankRegisterInput(queryFilter = page.toDomain())
    }
}
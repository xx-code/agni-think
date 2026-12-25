package dev.auguste.mcp.controllers

import dev.auguste.mcp.controllers.models.BankRegisterSearchModel
import kotlinx.coroutines.runBlocking
import org.springframework.ai.mcp.annotation.McpTool
import org.springframework.ai.mcp.annotation.McpToolParam
import org.springframework.stereotype.Component
import usecases.bank_registers.dto.GetAllBankRegisterInput
import usecases.bank_registers.dto.GetBankRegisterOutput
import usecases.dto.ListOutput
import usecases.interfaces.IUseCase

@Component
class BankRegisterController(
    private val getAllBankRegisters: IUseCase<GetAllBankRegisterInput, ListOutput<GetBankRegisterOutput>>
) {
    @McpTool(
        name = "getAllBankAccountRegisters",
        description = "List bank connections linked to the current user, including each connection's institution, active state, and linked app/bank account names. Use this to find which bank accounts are connected or map a bank account name to its app account UUID. The response excludes Plaid access credentials and sync cursors.",
        annotations = McpTool.McpAnnotations(
            title = "List linked bank accounts",
            readOnlyHint = true,
            destructiveHint = false,
            idempotentHint = true,
            openWorldHint = false,
        ),
    )
    fun getAllBankAccountRegisters(
        @McpToolParam(description = "Optional pagination and sorting settings. Omit or send an empty object to get the first 15 bank connections; set page.queryAll to true to return all matching connections.")
        input: BankRegisterSearchModel,
    ): ListOutput<GetBankRegisterOutput> {
        return runBlocking {
             getAllBankRegisters.execute(input.toDomain()).getOrThrow()
        }
    }
}
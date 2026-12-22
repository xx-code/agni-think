package dev.auguste.mcp.controllers.models

import adapters.dto.QueryFilter
import adapters.dto.QuerySortBy
import org.springframework.ai.mcp.annotation.McpToolParam

data class PageQuerySortModel(
    @field:McpToolParam(
        description = "Name of the field used to sort the results, for example \"title\" or \"dueDate\". Leave empty to keep the default order.",
        required = true,
    )
    val sortBy: String = "",

    @field:McpToolParam(
        description = "When true, results are sorted ascending. When false, results are sorted descending. Default: false.",
        required = false,
    )
    val ascending: Boolean = true
)

data class PageQueryModel(
    @field:McpToolParam(
        description = "Zero-based index of the first item to return. Use 0 for the first page. Default: 0.",
        required = true,
    )
    val offset: Int = 0,

    @field:McpToolParam(
        description = "Maximum number of items to return in one page. Prefer 10 to 50 to keep answers concise. Default: 15.",
        required = true,
    )
    val limit: Int = 15,

    @field:McpToolParam(
        description = "When true, ignore offset/limit and return every matching item. Use true only for small collections. Default: false.",
        required = true,
    )
    val queryAll: Boolean = false,

    @field:McpToolParam(
        description = "Sorting options. Omit this field if you don't need sorted value.",
        required = false,
    )
    val sortBy: PageQuerySortModel? = null

) {
    fun toDomain(): QueryFilter {
        return QueryFilter(
            offset = offset,
            limit = limit,
            queryAll = queryAll,
            sortBy = sortBy?.let { QuerySortBy(it.sortBy, it.ascending) } ?: QuerySortBy(""),
        )
    }
}

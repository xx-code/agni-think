package dev.auguste.rest_api.controllers.models

import adapters.dto.QuerySortBy
import com.fasterxml.jackson.databind.JavaType
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.type.TypeFactory
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import org.springframework.stereotype.Component
import org.springframework.core.convert.converter.Converter

data class ApiScheduleRepeaterModel(
    @field:NotNull("Period type must be defined")
    val period: String,
    @field:Min(1, "Interval must be greater than or equal to 1")
    val interval: Int
)

data class InternalModelOutput(
    val id: String,
    val value: String
)

@Component
class StringToQuerySortByConverter(
    private val objectMapper: ObjectMapper
) : Converter<String, QuerySortBy> {

    override fun convert(source: String): QuerySortBy {
        return objectMapper.readValue(source, QuerySortBy::class.java)
    }
}
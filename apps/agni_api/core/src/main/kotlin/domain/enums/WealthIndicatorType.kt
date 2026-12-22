package domain.enums

import domain.exceptions.ValidationException

enum class WealthIndicatorType (val value: String) {
    POOR("Poor"),
    WARNING("Warning"),
    GOOD("Good"),
    VERY_GOOD("VeryGood");

    override fun toString(): String {
        return value
    }

    fun description(): String {
        val desc = "The wealth indicator is the percentage of your net worth relative to your total income."
        return when (this) {
            POOR -> "$desc Poor, inferior to 5%"
            WARNING -> "$desc Warning, between 5% and 10%"
            GOOD -> "$desc Good, between 10% and 20%"
            VERY_GOOD -> "$desc Very Good, more than 20%"
        }
    }

    companion object {
        fun indicatorFromNetworth(networth: Double, totalIncome: Double): WealthIndicatorType {
            val percentNetworth = (networth * 100 / totalIncome)
            return if (percentNetworth < 5.0) POOR
                else if (percentNetworth > 5.0 && percentNetworth <= 10.0) WARNING
                else if (percentNetworth > 10.0 && percentNetworth <= 20.0) GOOD
                else VERY_GOOD
        }

        fun fromString(value: String): WealthIndicatorType {
            return WealthIndicatorType.entries.find { it.value.equals(value, ignoreCase = true) }
                ?: throw ValidationException.BadType("WealthIndicatorType", value)
        }
    }
}

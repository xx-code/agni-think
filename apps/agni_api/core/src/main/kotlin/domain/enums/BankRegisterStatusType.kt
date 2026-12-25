package domain.enums

import domain.exceptions.ValidationException

enum class BankRegisterStatusType(val value: String) {
    ACTIVE("Active"),
    NEED_AUTH("NeedAuth"),
    UN_ACTIVE("UnActive");

    override fun toString(): String {
        return value
    }
    companion object {
        fun fromString(value: String): BankRegisterStatusType {
            return entries.find { it.value.equals(value, ignoreCase = true) }
                ?: throw ValidationException.BadType("BankRegisterStatusType", value)
        }
    }
}
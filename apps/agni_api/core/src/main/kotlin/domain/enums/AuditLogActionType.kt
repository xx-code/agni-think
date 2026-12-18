package domain.enums

import domain.exceptions.ValidationException

enum class AuditLogActionType(val value: String) {
    UPDATE("Update"),
    CREATE("Create"),
    DELETE("Delete"),
    ARCHIVE("Archive");

    override fun toString(): String {
        return value
    }
    companion object {
        fun fromString(value: String): AuditLogActionType {
            return AuditLogActionType.entries.find { it.value.equals(value, ignoreCase = true) }
                ?: throw ValidationException.BadType("AuditLogActionType", value)
        }
    }
}
package domain.entities

import domain.value_objects.AccountLinked
import java.time.LocalDateTime
import java.util.UUID

class BankRegister(
    id: UUID = UUID.randomUUID(),
    val userId: UUID,
    institutionId: String,
    title: String,
    accessCode: String,
    accountsLinked: Set<AccountLinked> = setOf(),
    cursor: String = "",
    isActive: Boolean = true,
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
): Entity(id = id, createdAt = createdAt, updatedAt = updatedAt) {
    var title by cleanObservable(title, this)
    var institutionId by cleanObservable(institutionId, this)
    var accessCode by cleanObservable(accessCode, this)
    var cursor by cleanObservable(cursor, this)
    var isActive by cleanObservable(isActive, this)
    var accountsLinked by cleanObservable(accountsLinked, this)
}
package domain.entities

import domain.enums.PatrimonyType
import java.time.LocalDateTime
import java.util.UUID


class Patrimony(
    id: UUID = UUID.randomUUID(),
    val userId: UUID,
    title: String,
    amount: Double,
    accountIds: MutableSet<UUID> = mutableSetOf(),
    type: PatrimonyType,
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
    ): Entity(id = id, createdAt = createdAt, updatedAt = updatedAt) {

    var title: String by cleanObservable(title, this)

    var amount: Double by cleanObservable(amount, this)

    var type by cleanObservable(type, this)

    var accountIds: MutableSet<UUID> by cleanObservable(accountIds, this)
}
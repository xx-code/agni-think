package domain.entities

import java.time.LocalDateTime
import java.util.UUID


class ExternalTransaction(
    id: UUID = UUID.randomUUID(),
    val userId : UUID,
    val transactionId: String,
    accountId: String,
    amount: Double,
    dateTransaction: LocalDateTime,
    merchantName: String,
    categoryPrimary: String,
    categoryDetail: String,
    isTreated: Boolean,
    createdAt: LocalDateTime = LocalDateTime.now(),
    updatedAt: LocalDateTime = LocalDateTime.now()
): Entity(id, createdAt = createdAt, updatedAt = updatedAt) {
    var accountId by cleanObservable(accountId, this)
    var amount by cleanObservable(amount, this)
    var dateTransaction by cleanObservable(dateTransaction, this)
    var merchantName by cleanObservable(merchantName, this)
    var categoryPrimary by cleanObservable(categoryPrimary, this)
    var categoryDetail by cleanObservable(categoryDetail, this)
    var isTreated by cleanObservable(isTreated, this)
}
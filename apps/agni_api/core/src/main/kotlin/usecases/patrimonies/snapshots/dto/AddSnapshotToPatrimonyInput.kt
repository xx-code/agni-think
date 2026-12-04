package usecases.patrimonies.snapshots.dto

import domain.enums.PatrimonySnapshotStatusType
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

data class AddSnapshotToPatrimonyInput(
    val patrimonyId: UUID,
    val balance: Double,
    val status: PatrimonySnapshotStatusType,
    val date: LocalDate
)

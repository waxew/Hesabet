package com.waxew.hesabet.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.waxew.hesabet.domain.model.ObligationProgress

@Entity(
    tableName = "obligations",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["bookId"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PartyEntity::class,
            parentColumns = ["partyId"],
            childColumns = ["partyId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["bookId"]),
        Index(value = ["partyId"]),
        Index(value = ["bookId", "typeCode"]),
        Index(value = ["dueAt"])
    ]
)
data class ObligationEntity(
    @PrimaryKey val obligationId: String,
    val bookId: String,
    val partyId: String,
    val typeCode: String,
    val title: String,
    val description: String,
    val originalAmount: Long,
    val dueAt: Long?,
    val createdAt: Long,
    val updatedAt: Long,
    val isArchived: Boolean = false
)

data class ObligationSummaryRow(
    @Embedded val obligation: ObligationEntity,
    val totalSettled: Long,
    val settlementCount: Int
) {
    val remainingAmount: Long
        get() = (obligation.originalAmount - totalSettled).coerceAtLeast(0L)

    val progress: ObligationProgress
        get() = when {
            remainingAmount == 0L -> ObligationProgress.SETTLED
            totalSettled > 0L -> ObligationProgress.PARTIALLY_SETTLED
            else -> ObligationProgress.OPEN
        }
}

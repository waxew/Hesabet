package com.waxew.hesabet.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "journal_entries",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["bookId"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["bookId", "occurredAt"]),
        Index(value = ["createdAt"])
    ]
)
data class JournalEntryEntity(
    @PrimaryKey val entryId: String,
    val bookId: String,
    val title: String,
    val description: String,
    val kindCode: String,
    val amount: Long,
    val occurredAt: Long,
    val createdAt: Long
)


data class CashFlowSummary(
    val totalReceived: Long,
    val totalPaid: Long
)

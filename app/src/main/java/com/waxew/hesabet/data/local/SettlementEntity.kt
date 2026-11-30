package com.waxew.hesabet.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "settlements",
    foreignKeys = [
        ForeignKey(
            entity = ObligationEntity::class,
            parentColumns = ["obligationId"],
            childColumns = ["obligationId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = JournalEntryEntity::class,
            parentColumns = ["entryId"],
            childColumns = ["journalEntryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["obligationId"]),
        Index(value = ["journalEntryId"], unique = true)
    ]
)
data class SettlementEntity(
    @PrimaryKey val settlementId: String,
    val obligationId: String,
    val journalEntryId: String,
    val amount: Long,
    val occurredAt: Long,
    val notes: String,
    val createdAt: Long
)

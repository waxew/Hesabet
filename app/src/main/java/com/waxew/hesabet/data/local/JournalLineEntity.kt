package com.waxew.hesabet.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "journal_lines",
    foreignKeys = [
        ForeignKey(
            entity = JournalEntryEntity::class,
            parentColumns = ["entryId"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["accountId"],
            childColumns = ["accountId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["entryId"]),
        Index(value = ["accountId"]),
        Index(value = ["entryId", "accountId"])
    ]
)
data class JournalLineEntity(
    @PrimaryKey val lineId: String,
    val entryId: String,
    val accountId: String,
    val debitAmount: Long,
    val creditAmount: Long
)

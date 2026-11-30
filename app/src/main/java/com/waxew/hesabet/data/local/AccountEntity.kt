package com.waxew.hesabet.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "accounts",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["bookId"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["bookId"]),
        Index(value = ["bookId", "code"], unique = true)
    ]
)
data class AccountEntity(
    @PrimaryKey val accountId: String,
    val bookId: String,
    val code: String,
    val name: String,
    val typeCode: String,
    val normalBalance: String,
    val sortOrder: Int,
    val isSystem: Boolean = true,
    val isArchived: Boolean = false
)

data class AccountBalanceRow(
    val accountId: String,
    val bookId: String,
    val code: String,
    val name: String,
    val typeCode: String,
    val normalBalance: String,
    val sortOrder: Int,
    val isSystem: Boolean,
    val totalDebit: Long,
    val totalCredit: Long
) {
    val balance: Long
        get() = if (normalBalance == "DEBIT") {
            totalDebit - totalCredit
        } else {
            totalCredit - totalDebit
        }
}

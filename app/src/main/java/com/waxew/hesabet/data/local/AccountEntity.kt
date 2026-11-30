package com.waxew.hesabet.data.local

import androidx.room.ColumnInfo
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
        ),
        ForeignKey(
            entity = AccountEntity::class,
            parentColumns = ["accountId"],
            childColumns = ["parentAccountId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["bookId"]),
        Index(value = ["bookId", "code"], unique = true),
        Index(value = ["parentAccountId"])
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
    val isArchived: Boolean = false,
    val parentAccountId: String? = null,
    @ColumnInfo(defaultValue = "1") val allowPosting: Boolean = true,
    @ColumnInfo(defaultValue = "0") val isCashAccount: Boolean = false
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
    val totalCredit: Long,
    val parentAccountId: String? = null,
    val allowPosting: Boolean = true,
    val isCashAccount: Boolean = false
) {
    val balance: Long
        get() = if (normalBalance == "DEBIT") {
            totalDebit - totalCredit
        } else {
            totalCredit - totalDebit
        }
}

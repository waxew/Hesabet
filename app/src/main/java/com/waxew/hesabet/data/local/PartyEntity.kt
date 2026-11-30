package com.waxew.hesabet.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "parties",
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
        Index(value = ["bookId", "displayName"])
    ]
)
data class PartyEntity(
    @PrimaryKey val partyId: String,
    val bookId: String,
    val displayName: String,
    val kindCode: String,
    val phone: String,
    val alternatePhone: String,
    val email: String,
    val address: String,
    val nationalId: String,
    val companyRegistrationNumber: String,
    val notes: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isArchived: Boolean = false
)

data class PartySummaryRow(
    @Embedded val party: PartyEntity,
    val roleCodes: String,
    val totalReceived: Long,
    val totalPaid: Long,
    val transactionCount: Int
) {
    fun roles(): List<String> = roleCodes
        .split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() }
}

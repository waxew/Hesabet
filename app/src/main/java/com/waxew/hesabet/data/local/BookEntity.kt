package com.waxew.hesabet.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "books",
    foreignKeys = [
        ForeignKey(
            entity = LocalProfileEntity::class,
            parentColumns = ["profileId"],
            childColumns = ["ownerProfileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["ownerProfileId"]),
        Index(value = ["ownerProfileId", "name"])
    ]
)
data class BookEntity(
    @PrimaryKey val bookId: String,
    val ownerProfileId: String,
    val name: String,
    val typeCode: String,
    val baseMoneyUnit: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isArchived: Boolean = false
)

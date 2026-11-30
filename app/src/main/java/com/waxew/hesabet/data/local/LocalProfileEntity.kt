package com.waxew.hesabet.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "local_profiles",
    indices = [Index(value = ["profileId"], unique = true)]
)
data class LocalProfileEntity(
    @PrimaryKey val profileKey: String = "owner",
    val profileId: String,
    val createdAt: Long
)

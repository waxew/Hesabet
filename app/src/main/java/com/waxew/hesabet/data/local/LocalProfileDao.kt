package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LocalProfileDao {
    @Query("SELECT * FROM local_profiles LIMIT 1")
    suspend fun getLocalProfile(): LocalProfileEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfMissing(profile: LocalProfileEntity)
}

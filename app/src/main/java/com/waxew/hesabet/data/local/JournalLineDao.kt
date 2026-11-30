package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Insert

@Dao
interface JournalLineDao {
    @Insert
    suspend fun insertAll(lines: List<JournalLineEntity>)
}

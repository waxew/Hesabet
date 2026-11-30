package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Insert

@Dao
interface JournalEntryPartyDao {
    @Insert
    suspend fun insert(link: JournalEntryPartyEntity)
}

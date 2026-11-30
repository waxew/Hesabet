package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PartyRoleDao {
    @Query("DELETE FROM party_roles WHERE partyId = :partyId")
    suspend fun deleteForParty(partyId: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(roles: List<PartyRoleEntity>)
}

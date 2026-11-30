package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SettlementDao {
    @Query(
        """
        SELECT * FROM settlements
        WHERE obligationId = :obligationId
        ORDER BY occurredAt DESC, createdAt DESC
        """
    )
    fun observeForObligation(obligationId: String): Flow<List<SettlementEntity>>

    @Insert
    suspend fun insert(settlement: SettlementEntity)
}

package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalEntryDao {

    @Query(
        """
        SELECT * FROM journal_entries
        WHERE bookId = :bookId
        ORDER BY occurredAt DESC, createdAt DESC
        LIMIT 100
        """
    )
    fun observeRecent(bookId: String): Flow<List<JournalEntryEntity>>

    @Query(
        """
        SELECT
            COALESCE(SUM(
                CASE WHEN kindCode IN ('INCOME', 'RECEIVABLE_SETTLEMENT')
                    THEN amount ELSE 0 END
            ), 0) AS totalReceived,
            COALESCE(SUM(
                CASE WHEN kindCode IN ('EXPENSE', 'PAYABLE_SETTLEMENT')
                    THEN amount ELSE 0 END
            ), 0) AS totalPaid
        FROM journal_entries
        WHERE bookId = :bookId
        """
    )
    fun observeCashFlowSummary(bookId: String): Flow<CashFlowSummary>

    @Insert
    suspend fun insert(entry: JournalEntryEntity)
}

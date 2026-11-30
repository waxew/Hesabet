package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ObligationDao {
    @Query(
        """
        SELECT
            o.*,
            COALESCE(SUM(s.amount), 0) AS totalSettled,
            COUNT(s.settlementId) AS settlementCount
        FROM obligations o
        LEFT JOIN settlements s ON s.obligationId = o.obligationId
        WHERE o.bookId = :bookId AND o.isArchived = 0
        GROUP BY o.obligationId
        ORDER BY
            CASE WHEN o.dueAt IS NULL THEN 1 ELSE 0 END,
            o.dueAt ASC,
            o.createdAt DESC
        """
    )
    fun observeForBook(bookId: String): Flow<List<ObligationSummaryRow>>

    @Query(
        """
        SELECT
            o.*,
            COALESCE(SUM(s.amount), 0) AS totalSettled,
            COUNT(s.settlementId) AS settlementCount
        FROM obligations o
        LEFT JOIN settlements s ON s.obligationId = o.obligationId
        WHERE o.bookId = :bookId
          AND o.partyId = :partyId
          AND o.isArchived = 0
        GROUP BY o.obligationId
        ORDER BY o.createdAt DESC
        """
    )
    fun observeForParty(bookId: String, partyId: String): Flow<List<ObligationSummaryRow>>

    @Query(
        """
        SELECT * FROM obligations
        WHERE bookId = :bookId
          AND obligationId = :obligationId
          AND isArchived = 0
        LIMIT 1
        """
    )
    suspend fun findById(bookId: String, obligationId: String): ObligationEntity?

    @Query("SELECT COALESCE(SUM(amount), 0) FROM settlements WHERE obligationId = :obligationId")
    suspend fun sumSettled(obligationId: String): Long

    @Insert
    suspend fun insert(obligation: ObligationEntity)

    @Update
    suspend fun update(obligation: ObligationEntity)

    @Query(
        """
        UPDATE obligations SET isArchived = 1, updatedAt = :updatedAt
        WHERE bookId = :bookId AND obligationId = :obligationId AND isArchived = 0
        """
    )
    suspend fun archive(bookId: String, obligationId: String, updatedAt: Long): Int
}

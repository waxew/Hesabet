package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PartyDao {
    @Query(
        """
        SELECT
            p.*,
            COALESCE((
                SELECT group_concat(pr.roleCode, ',')
                FROM party_roles pr
                WHERE pr.partyId = p.partyId
            ), '') AS roleCodes,
            COALESCE(SUM(CASE WHEN je.kindCode IN ('INCOME', 'RECEIVABLE_SETTLEMENT') THEN je.amount ELSE 0 END), 0) AS totalReceived,
            COALESCE(SUM(CASE WHEN je.kindCode IN ('EXPENSE', 'PAYABLE_SETTLEMENT') THEN je.amount ELSE 0 END), 0) AS totalPaid,
            COUNT(je.entryId) AS transactionCount
        FROM parties p
        LEFT JOIN journal_entry_parties jep ON jep.partyId = p.partyId
        LEFT JOIN journal_entries je ON je.entryId = jep.entryId AND je.bookId = p.bookId
        WHERE p.bookId = :bookId AND p.isArchived = 0
        GROUP BY p.partyId
        ORDER BY p.updatedAt DESC, p.displayName COLLATE NOCASE ASC
        """
    )
    fun observeActiveParties(bookId: String): Flow<List<PartySummaryRow>>

    @Query("""
        SELECT * FROM parties
        WHERE bookId = :bookId AND partyId = :partyId AND isArchived = 0
        LIMIT 1
    """)
    suspend fun findById(bookId: String, partyId: String): PartyEntity?

    @Insert
    suspend fun insert(party: PartyEntity)

    @Update
    suspend fun update(party: PartyEntity)

    @Query("""
        UPDATE parties SET isArchived = 1, updatedAt = :updatedAt
        WHERE bookId = :bookId AND partyId = :partyId AND isArchived = 0
    """)
    suspend fun archive(bookId: String, partyId: String, updatedAt: Long): Int

    @Query("""
        SELECT * FROM journal_entries
        WHERE entryId IN (
            SELECT jep.entryId FROM journal_entry_parties jep
            INNER JOIN parties p ON p.partyId = jep.partyId
            WHERE p.bookId = :bookId AND p.partyId = :partyId
        )
        ORDER BY occurredAt DESC, createdAt DESC
        LIMIT 100
    """)
    fun observeEntriesForParty(bookId: String, partyId: String): Flow<List<JournalEntryEntity>>
}

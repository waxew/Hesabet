package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    @Query(
        """
        SELECT
            a.accountId AS accountId,
            a.bookId AS bookId,
            a.code AS code,
            a.name AS name,
            a.typeCode AS typeCode,
            a.normalBalance AS normalBalance,
            a.sortOrder AS sortOrder,
            a.isSystem AS isSystem,
            COALESCE(SUM(
                CASE WHEN e.entryId IS NOT NULL THEN l.debitAmount ELSE 0 END
            ), 0) AS totalDebit,
            COALESCE(SUM(
                CASE WHEN e.entryId IS NOT NULL THEN l.creditAmount ELSE 0 END
            ), 0) AS totalCredit
        FROM accounts a
        LEFT JOIN journal_lines l ON l.accountId = a.accountId
        LEFT JOIN journal_entries e
            ON e.entryId = l.entryId AND e.bookId = a.bookId
        WHERE a.bookId = :bookId
          AND a.isArchived = 0
        GROUP BY a.accountId
        ORDER BY a.sortOrder ASC
        """
    )
    fun observeBalances(bookId: String): Flow<List<AccountBalanceRow>>

    @Query(
        """
        SELECT * FROM accounts
        WHERE bookId = :bookId AND accountId = :accountId AND isArchived = 0
        LIMIT 1
        """
    )
    suspend fun findById(bookId: String, accountId: String): AccountEntity?

    @Query(
        """
        SELECT * FROM accounts
        WHERE bookId = :bookId AND code = :code AND isArchived = 0
        LIMIT 1
        """
    )
    suspend fun findByCode(bookId: String, code: String): AccountEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(accounts: List<AccountEntity>)
}

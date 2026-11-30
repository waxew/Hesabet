package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
            a.parentAccountId AS parentAccountId,
            a.allowPosting AS allowPosting,
            a.isCashAccount AS isCashAccount,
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
        ORDER BY
            CASE WHEN a.parentAccountId IS NULL THEN 0 ELSE 1 END,
            a.sortOrder ASC,
            a.code ASC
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
        WHERE bookId = :bookId AND code = :code
        LIMIT 1
        """
    )
    suspend fun findByCode(bookId: String, code: String): AccountEntity?

    @Query(
        """
        SELECT COUNT(*) FROM accounts
        WHERE bookId = :bookId AND parentAccountId = :parentAccountId AND isArchived = 0
        """
    )
    suspend fun countChildren(bookId: String, parentAccountId: String): Int

    @Query("SELECT COALESCE(MAX(sortOrder), 0) + 10 FROM accounts WHERE bookId = :bookId")
    suspend fun nextSortOrder(bookId: String): Int

    @Query(
        """
        SELECT COUNT(*) FROM journal_lines
        WHERE accountId = :accountId
        """
    )
    suspend fun countJournalLines(accountId: String): Int

    @Query(
        """
        SELECT COALESCE(SUM(debitAmount - creditAmount), 0)
        FROM journal_lines
        WHERE accountId = :accountId
        """
    )
    suspend fun netDebitMinusCredit(accountId: String): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(accounts: List<AccountEntity>)

    @Insert
    suspend fun insert(account: AccountEntity)

    @Update
    suspend fun update(account: AccountEntity)

    @Query(
        """
        UPDATE accounts
        SET isArchived = 1
        WHERE bookId = :bookId AND accountId = :accountId AND isSystem = 0 AND isArchived = 0
        """
    )
    suspend fun archive(bookId: String, accountId: String): Int

    @Query(
        """
        UPDATE accounts
        SET isArchived = 0
        WHERE bookId = :bookId AND accountId = :accountId AND isSystem = 0 AND isArchived = 1
        """
    )
    suspend fun restore(bookId: String, accountId: String): Int
}

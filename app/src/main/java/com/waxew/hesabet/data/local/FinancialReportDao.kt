package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FinancialReportDao {

    // تراز آزمایشی تا پایان روز انتخاب‌شده؛ فقط اسناد همین دفتر در محاسبه وارد می‌شوند.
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
            COALESCE(SUM(
                CASE
                    WHEN e.entryId IS NOT NULL
                     AND (:partyId IS NULL OR jep.entryId IS NOT NULL)
                    THEN l.debitAmount ELSE 0
                END
            ), 0) AS totalDebit,
            COALESCE(SUM(
                CASE
                    WHEN e.entryId IS NOT NULL
                     AND (:partyId IS NULL OR jep.entryId IS NOT NULL)
                    THEN l.creditAmount ELSE 0
                END
            ), 0) AS totalCredit
        FROM accounts a
        LEFT JOIN journal_lines l ON l.accountId = a.accountId
        LEFT JOIN journal_entries e
            ON e.entryId = l.entryId
           AND e.bookId = a.bookId
           AND e.occurredAt < :toExclusive
        LEFT JOIN journal_entry_parties jep
            ON jep.entryId = e.entryId
           AND (:partyId IS NULL OR jep.partyId = :partyId)
        WHERE a.bookId = :bookId
          AND a.isArchived = 0
        GROUP BY a.accountId
        ORDER BY a.sortOrder ASC, a.code ASC
        """
    )
    fun observeTrialBalance(
        bookId: String,
        toExclusive: Long,
        partyId: String?
    ): Flow<List<TrialBalanceRow>>

    // درآمد و هزینه بر اساس حساب‌های دفترکل و بازه زمانی انتخاب‌شده محاسبه می‌شوند.
    @Query(
        """
        SELECT
            a.accountId AS accountId,
            a.code AS code,
            a.name AS name,
            a.typeCode AS typeCode,
            COALESCE(SUM(
                CASE
                    WHEN e.entryId IS NOT NULL
                     AND (:partyId IS NULL OR jep.entryId IS NOT NULL)
                    THEN l.debitAmount ELSE 0
                END
            ), 0) AS totalDebit,
            COALESCE(SUM(
                CASE
                    WHEN e.entryId IS NOT NULL
                     AND (:partyId IS NULL OR jep.entryId IS NOT NULL)
                    THEN l.creditAmount ELSE 0
                END
            ), 0) AS totalCredit
        FROM accounts a
        LEFT JOIN journal_lines l ON l.accountId = a.accountId
        LEFT JOIN journal_entries e
            ON e.entryId = l.entryId
           AND e.bookId = a.bookId
           AND e.occurredAt >= :fromInclusive
           AND e.occurredAt < :toExclusive
        LEFT JOIN journal_entry_parties jep
            ON jep.entryId = e.entryId
           AND (:partyId IS NULL OR jep.partyId = :partyId)
        WHERE a.bookId = :bookId
          AND a.isArchived = 0
          AND a.typeCode IN ('INCOME', 'EXPENSE')
        GROUP BY a.accountId
        HAVING
            SUM(
                CASE
                    WHEN e.entryId IS NOT NULL
                     AND (:partyId IS NULL OR jep.entryId IS NOT NULL)
                    THEN 1 ELSE 0
                END
            ) > 0
        ORDER BY a.typeCode ASC, a.sortOrder ASC, a.code ASC
        """
    )
    fun observeIncomeExpense(
        bookId: String,
        fromInclusive: Long,
        toExclusive: Long,
        partyId: String?
    ): Flow<List<IncomeExpenseRow>>

    // مانده ابتدای دوره به‌صورت خالص بدهکار منهای بستانکار دریافت می‌شود.
    @Query(
        """
        SELECT COALESCE(SUM(l.debitAmount - l.creditAmount), 0)
        FROM journal_lines l
        INNER JOIN accounts a
            ON a.accountId = l.accountId
           AND a.bookId = :bookId
        INNER JOIN journal_entries e
            ON e.entryId = l.entryId
           AND e.bookId = :bookId
        LEFT JOIN journal_entry_parties jep ON jep.entryId = e.entryId
        WHERE l.accountId = :accountId
          AND e.occurredAt < :fromInclusive
          AND (:partyId IS NULL OR jep.partyId = :partyId)
        """
    )
    fun observeOpeningBalance(
        bookId: String,
        accountId: String,
        fromInclusive: Long,
        partyId: String?
    ): Flow<Long>

    // گردش حساب در بازه انتخابی، با تجمیع ردیف‌های یک سند برای همان حساب.
    @Query(
        """
        SELECT
            e.entryId AS entryId,
            e.title AS title,
            e.description AS description,
            e.kindCode AS kindCode,
            e.occurredAt AS occurredAt,
            COALESCE(SUM(l.debitAmount), 0) AS debitAmount,
            COALESCE(SUM(l.creditAmount), 0) AS creditAmount
        FROM journal_entries e
        INNER JOIN journal_lines l ON l.entryId = e.entryId
        INNER JOIN accounts a
            ON a.accountId = l.accountId
           AND a.bookId = :bookId
        LEFT JOIN journal_entry_parties jep ON jep.entryId = e.entryId
        WHERE e.bookId = :bookId
          AND l.accountId = :accountId
          AND e.occurredAt >= :fromInclusive
          AND e.occurredAt < :toExclusive
          AND (:partyId IS NULL OR jep.partyId = :partyId)
        GROUP BY e.entryId
        ORDER BY e.occurredAt ASC, e.createdAt ASC
        """
    )
    fun observeAccountStatement(
        bookId: String,
        accountId: String,
        fromInclusive: Long,
        toExclusive: Long,
        partyId: String?
    ): Flow<List<AccountStatementRow>>
}

package com.waxew.hesabet.data.repository

import com.waxew.hesabet.data.local.AccountStatementRow
import com.waxew.hesabet.data.local.FinancialReportDao
import com.waxew.hesabet.data.local.IncomeExpenseRow
import com.waxew.hesabet.data.local.TrialBalanceRow
import kotlinx.coroutines.flow.Flow

class FinancialReportRepository(
    private val reportDao: FinancialReportDao
) {
    fun observeTrialBalance(
        bookId: String,
        toExclusive: Long,
        partyId: String?
    ): Flow<List<TrialBalanceRow>> =
        reportDao.observeTrialBalance(bookId, toExclusive, partyId)

    fun observeIncomeExpense(
        bookId: String,
        fromInclusive: Long,
        toExclusive: Long,
        partyId: String?
    ): Flow<List<IncomeExpenseRow>> =
        reportDao.observeIncomeExpense(bookId, fromInclusive, toExclusive, partyId)

    fun observeOpeningBalance(
        bookId: String,
        accountId: String,
        fromInclusive: Long,
        partyId: String?
    ): Flow<Long> =
        reportDao.observeOpeningBalance(bookId, accountId, fromInclusive, partyId)

    fun observeAccountStatement(
        bookId: String,
        accountId: String,
        fromInclusive: Long,
        toExclusive: Long,
        partyId: String?
    ): Flow<List<AccountStatementRow>> =
        reportDao.observeAccountStatement(bookId, accountId, fromInclusive, toExclusive, partyId)
}

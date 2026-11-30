package com.waxew.hesabet.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class AccountBalanceRowTest {

    @Test
    fun calculatesDebitNormalBalance() {
        val account = row(normalBalance = "DEBIT", debit = 1_500L, credit = 400L)
        assertEquals(1_100L, account.balance)
    }

    @Test
    fun calculatesCreditNormalBalance() {
        val account = row(normalBalance = "CREDIT", debit = 200L, credit = 1_000L)
        assertEquals(800L, account.balance)
    }

    private fun row(normalBalance: String, debit: Long, credit: Long) =
        AccountBalanceRow(
            accountId = "account-1",
            bookId = "book-1",
            code = "1102",
            name = "حساب آزمایشی",
            typeCode = "ASSET",
            normalBalance = normalBalance,
            sortOrder = 10,
            isSystem = false,
            totalDebit = debit,
            totalCredit = credit
        )
}

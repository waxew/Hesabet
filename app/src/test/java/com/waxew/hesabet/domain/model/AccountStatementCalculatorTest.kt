package com.waxew.hesabet.domain.model

import com.waxew.hesabet.data.local.AccountStatementRow
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountStatementCalculatorTest {

    @Test
    fun calculatesDebitNormalBalance() {
        val entries = listOf(
            row("entry-1", debit = 500L, credit = 0L),
            row("entry-2", debit = 0L, credit = 200L)
        )

        val result = AccountStatementCalculator.calculate(
            openingDebitMinusCredit = 1_000L,
            normalBalance = "DEBIT",
            entries = entries
        )

        assertEquals(1_500L, result[0].runningBalance)
        assertEquals(1_300L, result[1].runningBalance)
    }

    @Test
    fun calculatesCreditNormalBalance() {
        val entries = listOf(
            row("entry-1", debit = 0L, credit = 300L),
            row("entry-2", debit = 100L, credit = 0L)
        )

        val result = AccountStatementCalculator.calculate(
            openingDebitMinusCredit = -2_000L,
            normalBalance = "CREDIT",
            entries = entries
        )

        assertEquals(2_300L, result[0].runningBalance)
        assertEquals(2_200L, result[1].runningBalance)
    }

    @Test
    fun supportsEmptyStatement() {
        val result = AccountStatementCalculator.calculate(
            openingDebitMinusCredit = 750L,
            normalBalance = "DEBIT",
            entries = emptyList()
        )
        assertEquals(0, result.size)
    }

    private fun row(id: String, debit: Long, credit: Long) = AccountStatementRow(
        entryId = id,
        title = "آزمون",
        description = "",
        kindCode = "INCOME",
        occurredAt = 1_000L,
        debitAmount = debit,
        creditAmount = credit
    )
}

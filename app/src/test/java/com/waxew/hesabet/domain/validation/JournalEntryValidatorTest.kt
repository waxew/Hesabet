package com.waxew.hesabet.domain.validation

import com.waxew.hesabet.domain.model.JournalLineDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JournalEntryValidatorTest {

    @Test
    fun acceptsBalancedEntry() {
        val lines = listOf(
            JournalLineDraft("cash", debitAmount = 250_000L, creditAmount = 0L),
            JournalLineDraft("income", debitAmount = 0L, creditAmount = 250_000L)
        )

        assertNull(JournalEntryValidator.validate(lines))
    }

    @Test
    fun rejectsUnbalancedEntry() {
        val lines = listOf(
            JournalLineDraft("cash", debitAmount = 250_000L, creditAmount = 0L),
            JournalLineDraft("income", debitAmount = 0L, creditAmount = 200_000L)
        )

        assertEquals(
            JournalValidationError.UNBALANCED,
            JournalEntryValidator.validate(lines)
        )
    }

    @Test
    fun rejectsLineWithBothSidesFilled() {
        val lines = listOf(
            JournalLineDraft("cash", debitAmount = 100L, creditAmount = 100L),
            JournalLineDraft("income", debitAmount = 0L, creditAmount = 100L)
        )

        assertEquals(
            JournalValidationError.BOTH_SIDES_FILLED,
            JournalEntryValidator.validate(lines)
        )
    }

    @Test
    fun rejectsNegativeAmount() {
        val lines = listOf(
            JournalLineDraft("cash", debitAmount = -10L, creditAmount = 0L),
            JournalLineDraft("income", debitAmount = 0L, creditAmount = -10L)
        )

        assertEquals(
            JournalValidationError.NON_POSITIVE_AMOUNT,
            JournalEntryValidator.validate(lines)
        )
    }
}

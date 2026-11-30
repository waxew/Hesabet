package com.waxew.hesabet.domain.validation

import com.waxew.hesabet.domain.model.JournalLineDraft

enum class JournalValidationError {
    TOO_FEW_LINES,
    NON_POSITIVE_AMOUNT,
    BOTH_SIDES_FILLED,
    UNBALANCED
}

object JournalEntryValidator {

    fun validate(lines: List<JournalLineDraft>): JournalValidationError? {
        if (lines.size < 2) return JournalValidationError.TOO_FEW_LINES

        if (lines.any { it.debitAmount < 0L || it.creditAmount < 0L }) {
            return JournalValidationError.NON_POSITIVE_AMOUNT
        }

        if (lines.any { (it.debitAmount > 0L) == (it.creditAmount > 0L) }) {
            return JournalValidationError.BOTH_SIDES_FILLED
        }

        val totalDebit = lines.sumOf { it.debitAmount }
        val totalCredit = lines.sumOf { it.creditAmount }

        if (totalDebit <= 0L || totalCredit <= 0L) {
            return JournalValidationError.NON_POSITIVE_AMOUNT
        }

        if (totalDebit != totalCredit) {
            return JournalValidationError.UNBALANCED
        }

        return null
    }
}

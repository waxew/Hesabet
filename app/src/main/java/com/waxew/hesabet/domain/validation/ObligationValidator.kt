package com.waxew.hesabet.domain.validation

import com.waxew.hesabet.domain.model.ObligationDraft
import com.waxew.hesabet.domain.model.SettlementDraft

enum class ObligationValidationError {
    PARTY_REQUIRED,
    EMPTY_TITLE,
    TITLE_TOO_LONG,
    INVALID_AMOUNT
}

enum class SettlementValidationError {
    OBLIGATION_REQUIRED,
    ACCOUNT_REQUIRED,
    INVALID_AMOUNT
}

object ObligationValidator {
    fun validate(draft: ObligationDraft): ObligationValidationError? =
        when {
            draft.partyId.isBlank() -> ObligationValidationError.PARTY_REQUIRED
            draft.title.trim().isEmpty() -> ObligationValidationError.EMPTY_TITLE
            draft.title.trim().length > 120 -> ObligationValidationError.TITLE_TOO_LONG
            draft.amount <= 0L -> ObligationValidationError.INVALID_AMOUNT
            else -> null
        }

    fun validateSettlement(draft: SettlementDraft): SettlementValidationError? =
        when {
            draft.obligationId.isBlank() -> SettlementValidationError.OBLIGATION_REQUIRED
            draft.accountId.isBlank() -> SettlementValidationError.ACCOUNT_REQUIRED
            draft.amount <= 0L -> SettlementValidationError.INVALID_AMOUNT
            else -> null
        }
}

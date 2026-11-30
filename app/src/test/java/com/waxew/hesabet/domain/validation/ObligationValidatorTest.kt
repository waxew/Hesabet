package com.waxew.hesabet.domain.validation

import com.waxew.hesabet.domain.model.ObligationDraft
import com.waxew.hesabet.domain.model.ObligationType
import com.waxew.hesabet.domain.model.SettlementDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObligationValidatorTest {
    @Test
    fun acceptsValidReceivable() {
        val draft = ObligationDraft(
            partyId = "party-1",
            type = ObligationType.RECEIVABLE,
            title = "طلب بابت فروش",
            amount = 1_500_000L
        )
        assertNull(ObligationValidator.validate(draft))
    }

    @Test
    fun rejectsEmptyTitle() {
        val draft = ObligationDraft(
            partyId = "party-1",
            type = ObligationType.PAYABLE,
            title = " ",
            amount = 100_000L
        )
        assertEquals(
            ObligationValidationError.EMPTY_TITLE,
            ObligationValidator.validate(draft)
        )
    }

    @Test
    fun rejectsNonPositiveAmount() {
        val draft = ObligationDraft(
            partyId = "party-1",
            type = ObligationType.RECEIVABLE,
            title = "طلب",
            amount = 0L
        )
        assertEquals(
            ObligationValidationError.INVALID_AMOUNT,
            ObligationValidator.validate(draft)
        )
    }

    @Test
    fun rejectsInvalidSettlementAmount() {
        val draft = SettlementDraft(
            obligationId = "obligation-1",
            accountId = "cash-1",
            amount = -1L
        )
        assertEquals(
            SettlementValidationError.INVALID_AMOUNT,
            ObligationValidator.validateSettlement(draft)
        )
    }
}

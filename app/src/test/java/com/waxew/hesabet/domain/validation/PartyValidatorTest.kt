package com.waxew.hesabet.domain.validation

import com.waxew.hesabet.domain.model.PartyDraft
import com.waxew.hesabet.domain.model.PartyKind
import com.waxew.hesabet.domain.model.PartyRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PartyValidatorTest {
    @Test
    fun acceptsValidPersianPerson() {
        val draft = PartyDraft(
            displayName = "علی رضایی",
            kindCode = PartyKind.PERSON.code,
            phone = "09120000000",
            roles = listOf(PartyRole.CUSTOMER)
        )
        assertNull(PartyValidator.validate(draft))
    }

    @Test
    fun rejectsBlankName() {
        val draft = PartyDraft(displayName = "  ", kindCode = PartyKind.PERSON.code)
        assertEquals(PartyValidationError.EMPTY_NAME, PartyValidator.validate(draft))
    }

    @Test
    fun rejectsInvalidKind() {
        val draft = PartyDraft(displayName = "شرکت نمونه", kindCode = "UNKNOWN")
        assertEquals(PartyValidationError.INVALID_KIND, PartyValidator.validate(draft))
    }

    @Test
    fun rejectsInvalidEmailShape() {
        val draft = PartyDraft(
            displayName = "شخص نمونه",
            kindCode = PartyKind.PERSON.code,
            email = "invalid-email"
        )
        assertEquals(PartyValidationError.EMAIL_INVALID, PartyValidator.validate(draft))
    }
}

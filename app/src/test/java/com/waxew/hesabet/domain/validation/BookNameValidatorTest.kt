package com.waxew.hesabet.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BookNameValidatorTest {
    @Test
    fun rejectsBlankName() {
        assertEquals(BookNameValidationError.EMPTY, BookNameValidator.validate("   "))
    }

    @Test
    fun acceptsPersianBookName() {
        assertNull(BookNameValidator.validate("دفتر شخصی من"))
    }

    @Test
    fun rejectsNameLongerThanSixtyCharacters() {
        assertEquals(
            BookNameValidationError.TOO_LONG,
            BookNameValidator.validate("الف".repeat(61))
        )
    }

    @Test
    fun rejectsControlCharacters() {
        assertEquals(
            BookNameValidationError.CONTROL_CHARACTER,
            BookNameValidator.validate("دفتر\nجدید")
        )
    }
}

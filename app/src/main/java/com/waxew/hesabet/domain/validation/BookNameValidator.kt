package com.waxew.hesabet.domain.validation

enum class BookNameValidationError {
    EMPTY,
    TOO_LONG,
    CONTROL_CHARACTER
}

object BookNameValidator {
    const val MAX_LENGTH = 60

    fun validate(value: String): BookNameValidationError? {
        val normalized = value.trim()
        return when {
            normalized.isEmpty() -> BookNameValidationError.EMPTY
            normalized.length > MAX_LENGTH -> BookNameValidationError.TOO_LONG
            normalized.any { Character.isISOControl(it) } ->
                BookNameValidationError.CONTROL_CHARACTER
            else -> null
        }
    }
}

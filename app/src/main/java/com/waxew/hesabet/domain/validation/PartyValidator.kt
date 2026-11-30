package com.waxew.hesabet.domain.validation

import com.waxew.hesabet.domain.model.PartyDraft
import com.waxew.hesabet.domain.model.PartyKind

enum class PartyValidationError {
    EMPTY_NAME,
    NAME_TOO_LONG,
    INVALID_KIND,
    PHONE_TOO_LONG,
    EMAIL_INVALID,
    NATIONAL_ID_TOO_LONG
}

object PartyValidator {
    fun validate(draft: PartyDraft): PartyValidationError? {
        val name = draft.displayName.trim()
        val email = draft.email.trim()
        val phone = draft.phone.trim()
        val nationalId = draft.nationalId.trim()

        return when {
            name.isEmpty() -> PartyValidationError.EMPTY_NAME
            name.length > 100 -> PartyValidationError.NAME_TOO_LONG
            PartyKind.entries.none { it.code == draft.kindCode } -> PartyValidationError.INVALID_KIND
            phone.length > 32 || draft.alternatePhone.trim().length > 32 ->
                PartyValidationError.PHONE_TOO_LONG
            email.isNotEmpty() && (!email.contains("@") || email.startsWith("@") || email.endsWith("@")) ->
                PartyValidationError.EMAIL_INVALID
            nationalId.length > 32 -> PartyValidationError.NATIONAL_ID_TOO_LONG
            else -> null
        }
    }
}

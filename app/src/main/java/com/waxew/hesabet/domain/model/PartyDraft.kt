package com.waxew.hesabet.domain.model

data class PartyDraft(
    val displayName: String,
    val kindCode: String,
    val phone: String = "",
    val alternatePhone: String = "",
    val email: String = "",
    val address: String = "",
    val nationalId: String = "",
    val companyRegistrationNumber: String = "",
    val notes: String = "",
    val roles: List<PartyRole> = emptyList()
)

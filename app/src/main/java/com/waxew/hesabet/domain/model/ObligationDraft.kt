package com.waxew.hesabet.domain.model

data class ObligationDraft(
    val partyId: String,
    val type: ObligationType,
    val title: String,
    val amount: Long,
    val dueAt: Long? = null,
    val description: String = ""
)

data class SettlementDraft(
    val obligationId: String,
    val accountId: String,
    val amount: Long,
    val occurredAt: Long = System.currentTimeMillis(),
    val notes: String = ""
)

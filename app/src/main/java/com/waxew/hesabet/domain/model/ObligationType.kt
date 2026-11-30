package com.waxew.hesabet.domain.model

enum class ObligationType(
    val code: String,
    val title: String,
    val creationEntryKind: String,
    val settlementEntryKind: String
) {
    RECEIVABLE(
        "RECEIVABLE",
        "طلب از دیگران",
        "RECEIVABLE_CREATED",
        "RECEIVABLE_SETTLEMENT"
    ),
    PAYABLE(
        "PAYABLE",
        "بدهی به دیگران",
        "PAYABLE_CREATED",
        "PAYABLE_SETTLEMENT"
    );

    companion object {
        fun fromCode(code: String): ObligationType? =
            entries.firstOrNull { it.code == code }
    }
}

enum class ObligationProgress(val title: String) {
    OPEN("تسویه‌نشده"),
    PARTIALLY_SETTLED("تسویه جزئی"),
    SETTLED("تسویه کامل")
}

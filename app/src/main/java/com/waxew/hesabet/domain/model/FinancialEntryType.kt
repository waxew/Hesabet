package com.waxew.hesabet.domain.model

enum class FinancialEntryType(
    val code: String,
    val title: String
) {
    INCOME("INCOME", "دریافت / درآمد"),
    EXPENSE("EXPENSE", "پرداخت / هزینه"),
    TRANSFER("TRANSFER", "انتقال بین حساب‌ها"),
    OPENING("OPENING", "موجودی اولیه"),
    RECEIVABLE("RECEIVABLE_CREATED", "ثبت طلب"),
    PAYABLE("PAYABLE_CREATED", "ثبت بدهی"),
    RECEIVABLE_SETTLEMENT("RECEIVABLE_SETTLEMENT", "وصول طلب"),
    PAYABLE_SETTLEMENT("PAYABLE_SETTLEMENT", "پرداخت بدهی");

    companion object {
        fun fromCode(code: String): FinancialEntryType =
            entries.firstOrNull { it.code == code } ?: EXPENSE
    }
}

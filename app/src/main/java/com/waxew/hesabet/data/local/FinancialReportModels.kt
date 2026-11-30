package com.waxew.hesabet.data.local

data class TrialBalanceRow(
    val accountId: String,
    val bookId: String,
    val code: String,
    val name: String,
    val typeCode: String,
    val normalBalance: String,
    val sortOrder: Int,
    val totalDebit: Long,
    val totalCredit: Long
) {
    // مانده هر حساب بر اساس ماهیت بدهکار یا بستانکار در ستون صحیح تراز نمایش داده می‌شود.
    val debitBalance: Long
        get() = (totalDebit - totalCredit).coerceAtLeast(0L)

    val creditBalance: Long
        get() = (totalCredit - totalDebit).coerceAtLeast(0L)
}

data class IncomeExpenseRow(
    val accountId: String,
    val code: String,
    val name: String,
    val typeCode: String,
    val totalDebit: Long,
    val totalCredit: Long
) {
    val amount: Long
        get() = if (typeCode == "INCOME") {
            totalCredit - totalDebit
        } else {
            totalDebit - totalCredit
        }
}

data class AccountStatementRow(
    val entryId: String,
    val title: String,
    val description: String,
    val kindCode: String,
    val occurredAt: Long,
    val debitAmount: Long,
    val creditAmount: Long
)

data class ReportTotals(
    val totalDebit: Long = 0L,
    val totalCredit: Long = 0L
) {
    val isBalanced: Boolean
        get() = totalDebit == totalCredit
}

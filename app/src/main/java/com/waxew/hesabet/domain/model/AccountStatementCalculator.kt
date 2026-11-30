package com.waxew.hesabet.domain.model

import com.waxew.hesabet.data.local.AccountStatementRow

data class StatementBalanceRow(
    val entry: AccountStatementRow,
    val runningBalance: Long
)

object AccountStatementCalculator {
    // مانده خالص SQL به شکل بدهکار منهای بستانکار است؛ این تابع آن را با ماهیت حساب هماهنگ می‌کند.
    fun calculate(
        openingDebitMinusCredit: Long,
        normalBalance: String,
        entries: List<AccountStatementRow>
    ): List<StatementBalanceRow> {
        var balance = if (normalBalance == "CREDIT") {
            -openingDebitMinusCredit
        } else {
            openingDebitMinusCredit
        }

        return entries.map { entry ->
            balance += if (normalBalance == "CREDIT") {
                entry.creditAmount - entry.debitAmount
            } else {
                entry.debitAmount - entry.creditAmount
            }
            StatementBalanceRow(entry, balance)
        }
    }
}

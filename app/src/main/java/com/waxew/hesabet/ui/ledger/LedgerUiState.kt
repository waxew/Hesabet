package com.waxew.hesabet.ui.ledger

import com.waxew.hesabet.data.local.AccountBalanceRow
import com.waxew.hesabet.data.local.CashFlowSummary
import com.waxew.hesabet.data.local.JournalEntryEntity

data class LedgerUiState(
    val bookId: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val accounts: List<AccountBalanceRow> = emptyList(),
    val entries: List<JournalEntryEntity> = emptyList(),
    val cashFlowSummary: CashFlowSummary = CashFlowSummary(0L, 0L),
    val message: String? = null
)

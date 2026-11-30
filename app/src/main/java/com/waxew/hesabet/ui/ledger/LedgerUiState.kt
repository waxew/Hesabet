package com.waxew.hesabet.ui.ledger

import com.waxew.hesabet.data.local.AccountBalanceRow
import com.waxew.hesabet.data.local.JournalEntryEntity

data class LedgerUiState(
    val bookId: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val accounts: List<AccountBalanceRow> = emptyList(),
    val entries: List<JournalEntryEntity> = emptyList(),
    val message: String? = null
)

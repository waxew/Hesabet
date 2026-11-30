package com.waxew.hesabet.ui.parties

import com.waxew.hesabet.data.local.JournalEntryEntity
import com.waxew.hesabet.data.local.PartySummaryRow

data class PartyUiState(
    val bookId: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val parties: List<PartySummaryRow> = emptyList(),
    val selectedPartyId: String? = null,
    val selectedPartyEntries: List<JournalEntryEntity> = emptyList(),
    val searchQuery: String = "",
    val message: String? = null
)

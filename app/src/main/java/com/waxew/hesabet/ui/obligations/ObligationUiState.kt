package com.waxew.hesabet.ui.obligations

import com.waxew.hesabet.data.local.ObligationSummaryRow
import com.waxew.hesabet.data.local.SettlementEntity

data class ObligationUiState(
    val bookId: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val obligations: List<ObligationSummaryRow> = emptyList(),
    val selectedObligationId: String? = null,
    val settlements: List<SettlementEntity> = emptyList(),
    val message: String? = null
)

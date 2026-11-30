package com.waxew.hesabet.ui.obligations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.waxew.hesabet.data.repository.CreateObligationResult
import com.waxew.hesabet.data.repository.ObligationCreationError
import com.waxew.hesabet.data.repository.ObligationRepository
import com.waxew.hesabet.data.repository.SettleObligationResult
import com.waxew.hesabet.data.repository.SettlementError
import com.waxew.hesabet.domain.model.ObligationDraft
import com.waxew.hesabet.domain.model.SettlementDraft
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ObligationViewModel(private val repository: ObligationRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ObligationUiState())
    val uiState = _uiState.asStateFlow()
    private var obligationsJob: Job? = null
    private var settlementsJob: Job? = null

    fun selectBook(bookId: String) {
        if (_uiState.value.bookId == bookId && obligationsJob?.isActive == true) return
        obligationsJob?.cancel()
        settlementsJob?.cancel()
        _uiState.update {
            it.copy(
                bookId = bookId,
                isLoading = true,
                obligations = emptyList(),
                selectedObligationId = null,
                settlements = emptyList()
            )
        }
        obligationsJob = viewModelScope.launch {
            try {
                repository.ensureControlAccounts(bookId)
                repository.observeForBook(bookId).collect { items ->
                    _uiState.update { it.copy(isLoading = false, obligations = items) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, message = "بارگذاری بدهی‌ها و طلب‌ها انجام نشد.") }
            }
        }
    }

    fun selectObligation(obligationId: String) {
        settlementsJob?.cancel()
        _uiState.update {
            it.copy(selectedObligationId = obligationId, settlements = emptyList())
        }
        settlementsJob = viewModelScope.launch {
            try {
                repository.observeSettlements(obligationId).collect { items ->
                    _uiState.update {
                        if (it.selectedObligationId == obligationId) it.copy(settlements = items) else it
                    }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(message = "سوابق تسویه بارگذاری نشد.") }
            }
        }
    }

    fun closeDetails() {
        settlementsJob?.cancel()
        _uiState.update { it.copy(selectedObligationId = null, settlements = emptyList()) }
    }

    fun createObligation(draft: ObligationDraft) {
        val bookId = _uiState.value.bookId ?: return
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                when (val result = repository.createObligation(bookId, draft)) {
                    is CreateObligationResult.Created -> {
                        _uiState.update {
                            it.copy(isSaving = false, message = "طلب یا بدهی ثبت شد.")
                        }
                        selectObligation(result.obligationId)
                    }
                    is CreateObligationResult.Rejected -> _uiState.update {
                        it.copy(isSaving = false, message = result.reason.toPersianMessage())
                    }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false, message = "ثبت مورد مالی انجام نشد.") }
            }
        }
    }

    fun settleObligation(draft: SettlementDraft) {
        val bookId = _uiState.value.bookId ?: return
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                when (val result = repository.settleObligation(bookId, draft)) {
                    is SettleObligationResult.Settled -> {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                message = if (result.remainingAmount == 0L) {
                                    "تسویه کامل انجام شد."
                                } else {
                                    "تسویه ثبت شد؛ مانده باقی‌مانده: " + result.remainingAmount
                                }
                            )
                        }
                    }
                    is SettleObligationResult.Rejected -> _uiState.update {
                        it.copy(isSaving = false, message = result.reason.toPersianMessage())
                    }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false, message = "ثبت تسویه انجام نشد.") }
            }
        }
    }

    fun archiveObligation(obligationId: String) {
        val bookId = _uiState.value.bookId ?: return
        viewModelScope.launch {
            try {
                val archived = repository.archiveObligation(bookId, obligationId)
                closeDetails()
                _uiState.update {
                    it.copy(message = if (archived) "مورد مالی بایگانی شد." else "مورد مالی پیدا نشد.")
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(message = "بایگانی مورد مالی انجام نشد.") }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun ObligationCreationError.toPersianMessage(): String = when (this) {
        ObligationCreationError.PARTY_NOT_FOUND -> "طرف‌حساب انتخاب‌شده پیدا نشد."
        ObligationCreationError.EMPTY_TITLE -> "عنوان را وارد کن."
        ObligationCreationError.TITLE_TOO_LONG -> "عنوان نباید بیشتر از ۱۲۰ نویسه باشد."
        ObligationCreationError.INVALID_AMOUNT -> "مبلغ باید بیشتر از صفر باشد."
        ObligationCreationError.ACCOUNT_SETUP_FAILED -> "حساب‌های کنترلی دفتر آماده نیستند."
        ObligationCreationError.JOURNAL_INVALID -> "سند مالی معتبر نیست."
    }

    private fun SettlementError.toPersianMessage(): String = when (this) {
        SettlementError.OBLIGATION_NOT_FOUND -> "طلب یا بدهی پیدا نشد."
        SettlementError.ACCOUNT_NOT_FOUND -> "حساب انتخاب‌شده پیدا نشد."
        SettlementError.INVALID_ACCOUNT_TYPE -> "برای تسویه باید حساب صندوق، بانک یا کیف پول انتخاب شود."
        SettlementError.INVALID_AMOUNT -> "مبلغ تسویه باید بیشتر از صفر باشد."
        SettlementError.OVER_SETTLEMENT -> "مبلغ تسویه از مانده باقی‌مانده بیشتر است."
        SettlementError.JOURNAL_INVALID -> "سند تسویه معتبر نیست."
    }

    class Factory(private val repository: ObligationRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ObligationViewModel::class.java)) {
                return ObligationViewModel(repository) as T
            }
            throw IllegalArgumentException("مدل نمایشی ناشناخته است.")
        }
    }
}

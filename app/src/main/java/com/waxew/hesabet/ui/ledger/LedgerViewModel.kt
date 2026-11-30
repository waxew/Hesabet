package com.waxew.hesabet.ui.ledger

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.waxew.hesabet.data.repository.CreateEntryResult
import com.waxew.hesabet.data.repository.EntryCreationError
import com.waxew.hesabet.data.repository.LedgerRepository
import com.waxew.hesabet.domain.model.FinancialEntryType
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LedgerViewModel(private val repository: LedgerRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(LedgerUiState())
    val uiState = _uiState.asStateFlow()
    private var observationJob: Job? = null

    fun selectBook(bookId: String) {
        if (_uiState.value.bookId == bookId && observationJob?.isActive == true) return
        observationJob?.cancel()
        _uiState.update {
            it.copy(
                bookId = bookId,
                isLoading = true,
                accounts = emptyList(),
                entries = emptyList(),
                cashFlowSummary = com.waxew.hesabet.data.local.CashFlowSummary(0L, 0L)
            )
        }
        observationJob = viewModelScope.launch {
            try {
                repository.ensureDefaultAccounts(bookId)
                combine(
                    repository.observeAccountBalances(bookId),
                    repository.observeRecentEntries(bookId),
                    repository.observeCashFlowSummary(bookId)
                ) { accounts, entries, cashFlowSummary ->
                    Triple(accounts, entries, cashFlowSummary)
                }.collect { (accounts, entries, cashFlowSummary) ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            accounts = accounts,
                            entries = entries,
                            cashFlowSummary = cashFlowSummary
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, message = "بارگذاری اطلاعات مالی انجام نشد.") }
            }
        }
    }

    fun createEntry(
        type: FinancialEntryType,
        title: String,
        amount: Long,
        primaryAccountId: String,
        secondaryAccountId: String? = null,
        description: String = "",
        partyId: String? = null
    ) {
        val bookId = _uiState.value.bookId ?: return
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                when (val result = repository.createEntry(
                    bookId = bookId,
                    type = type,
                    title = title,
                    amount = amount,
                    primaryAccountId = primaryAccountId,
                    secondaryAccountId = secondaryAccountId,
                    description = description,
                    partyId = partyId
                )) {
                    is CreateEntryResult.Created -> _uiState.update {
                        it.copy(isSaving = false, message = "تراکنش " + result.entry.title + " ثبت شد.")
                    }
                    is CreateEntryResult.Rejected -> _uiState.update {
                        it.copy(isSaving = false, message = result.reason.toPersianMessage())
                    }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false, message = "ثبت تراکنش انجام نشد؛ دوباره تلاش کن.") }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun EntryCreationError.toPersianMessage(): String = when (this) {
        EntryCreationError.INVALID_AMOUNT -> "مبلغ باید بیشتر از صفر باشد."
        EntryCreationError.EMPTY_TITLE -> "عنوان تراکنش را وارد کن."
        EntryCreationError.ACCOUNT_NOT_FOUND -> "حساب انتخاب‌شده پیدا نشد."
        EntryCreationError.INVALID_ACCOUNT_TYPE -> "برای این عملیات باید حساب مالی معتبری انتخاب کنی."
        EntryCreationError.SAME_TRANSFER_ACCOUNT -> "حساب مبدأ و مقصد باید متفاوت باشند."
        EntryCreationError.SYSTEM_ACCOUNT_MISSING -> "حساب سیستمی دفتر پیدا نشد؛ برنامه را دوباره باز کن."
        EntryCreationError.PARTY_NOT_FOUND -> "طرف‌حساب انتخاب‌شده پیدا نشد."
        EntryCreationError.PARTY_NOT_ALLOWED -> "برای انتقال و موجودی اولیه نمی‌توان طرف‌حساب ثبت کرد."
        EntryCreationError.INVALID_ENTRY_TYPE -> "این نوع سند باید از بخش اختصاصی طلب و بدهی ثبت شود."
        EntryCreationError.INVALID_JOURNAL -> "سند مالی توازن لازم را ندارد و ثبت نشد."
    }

    class Factory(private val repository: LedgerRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(LedgerViewModel::class.java)) return LedgerViewModel(repository) as T
            throw IllegalArgumentException("مدل نمایشی ناشناخته است.")
        }
    }
}

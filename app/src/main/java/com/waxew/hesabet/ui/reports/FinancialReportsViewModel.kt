package com.waxew.hesabet.ui.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.waxew.hesabet.data.local.AccountStatementRow
import com.waxew.hesabet.data.local.IncomeExpenseRow
import com.waxew.hesabet.data.local.TrialBalanceRow
import com.waxew.hesabet.data.repository.FinancialReportRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FinancialReportTab(val title: String) {
    TRIAL_BALANCE("تراز آزمایشی"),
    INCOME_EXPENSE("درآمد و هزینه"),
    ACCOUNT_STATEMENT("گردش حساب")
}

data class FinancialReportsUiState(
    val bookId: String? = null,
    val isLoading: Boolean = false,
    val activeTab: FinancialReportTab = FinancialReportTab.TRIAL_BALANCE,
    val fromDateUtcMillis: Long = dateToUtcMillis(LocalDate.now().withDayOfMonth(1)),
    val toDateUtcMillis: Long = dateToUtcMillis(LocalDate.now()),
    val selectedAccountId: String? = null,
    val selectedPartyId: String? = null,
    val trialBalance: List<TrialBalanceRow> = emptyList(),
    val incomeExpense: List<IncomeExpenseRow> = emptyList(),
    val openingBalanceDebitMinusCredit: Long = 0L,
    val statement: List<AccountStatementRow> = emptyList(),
    val message: String? = null
)

class FinancialReportsViewModel(
    private val repository: FinancialReportRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(FinancialReportsUiState())
    val uiState = _uiState.asStateFlow()
    private var reportJob: Job? = null

    fun selectBook(bookId: String, defaultAccountId: String?) {
        val current = _uiState.value
        if (current.bookId == bookId) {
            if (current.selectedAccountId == null && defaultAccountId != null) {
                _uiState.update { it.copy(selectedAccountId = defaultAccountId) }
                refresh()
            }
            return
        }

        reportJob?.cancel()
        _uiState.update {
            it.copy(
                bookId = bookId,
                selectedAccountId = defaultAccountId,
                selectedPartyId = null,
                trialBalance = emptyList(),
                incomeExpense = emptyList(),
                statement = emptyList(),
                openingBalanceDebitMinusCredit = 0L,
                isLoading = true
            )
        }
        refresh()
    }

    fun selectTab(tab: FinancialReportTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectAccount(accountId: String) {
        if (_uiState.value.selectedAccountId == accountId) return
        _uiState.update { it.copy(selectedAccountId = accountId) }
        refresh()
    }

    fun selectParty(partyId: String?) {
        if (_uiState.value.selectedPartyId == partyId) return
        _uiState.update { it.copy(selectedPartyId = partyId) }
        refresh()
    }

    fun setDateRange(fromUtcMillis: Long, toUtcMillis: Long) {
        if (fromUtcMillis > toUtcMillis) {
            _uiState.update { it.copy(message = "تاریخ شروع نباید بعد از تاریخ پایان باشد.") }
            return
        }
        _uiState.update {
            it.copy(fromDateUtcMillis = fromUtcMillis, toDateUtcMillis = toUtcMillis)
        }
        refresh()
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun refresh() {
        val current = _uiState.value
        val bookId = current.bookId ?: return
        val fromInclusive = datePickerMillisToLocalStart(current.fromDateUtcMillis)
        val toExclusive = datePickerMillisToLocalStart(current.toDateUtcMillis, includeNextDay = true)
        val partyId = current.selectedPartyId
        val accountId = current.selectedAccountId

        reportJob?.cancel()
        _uiState.update { it.copy(isLoading = true) }

        val trialBalanceFlow = repository.observeTrialBalance(
            bookId = bookId,
            toExclusive = toExclusive,
            partyId = partyId
        )
        val incomeExpenseFlow = repository.observeIncomeExpense(
            bookId = bookId,
            fromInclusive = fromInclusive,
            toExclusive = toExclusive,
            partyId = partyId
        )
        val openingBalanceFlow = if (accountId == null) {
            flowOf(0L)
        } else {
            repository.observeOpeningBalance(
                bookId = bookId,
                accountId = accountId,
                fromInclusive = fromInclusive,
                partyId = partyId
            )
        }
        val statementFlow = if (accountId == null) {
            flowOf(emptyList())
        } else {
            repository.observeAccountStatement(
                bookId = bookId,
                accountId = accountId,
                fromInclusive = fromInclusive,
                toExclusive = toExclusive,
                partyId = partyId
            )
        }

        reportJob = viewModelScope.launch {
            try {
                combine(
                    trialBalanceFlow,
                    incomeExpenseFlow,
                    openingBalanceFlow,
                    statementFlow
                ) { trial, incomeExpense, opening, statement ->
                    ReportSnapshot(trial, incomeExpense, opening, statement)
                }.collect { snapshot ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            trialBalance = snapshot.trialBalance,
                            incomeExpense = snapshot.incomeExpense,
                            openingBalanceDebitMinusCredit = snapshot.openingBalance,
                            statement = snapshot.statement
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, message = "تهیه گزارش انجام نشد؛ دوباره تلاش کن.")
                }
            }
        }
    }

    private data class ReportSnapshot(
        val trialBalance: List<TrialBalanceRow>,
        val incomeExpense: List<IncomeExpenseRow>,
        val openingBalance: Long,
        val statement: List<AccountStatementRow>
    )

    class Factory(
        private val repository: FinancialReportRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FinancialReportsViewModel::class.java)) {
                return FinancialReportsViewModel(repository) as T
            }
            throw IllegalArgumentException("مدل نمایشی ناشناخته است.")
        }
    }
}

// تاریخ انتخاب‌شده در Material DatePicker بر مبنای نیمه‌شب UTC است.
// برای مقایسه با زمان ثبت تراکنش، آن را به ابتدای روز محلی دستگاه تبدیل می‌کنیم.
private fun datePickerMillisToLocalStart(
    utcMillis: Long,
    includeNextDay: Boolean = false
): Long {
    val date = Instant.ofEpochMilli(utcMillis)
        .atZone(ZoneOffset.UTC)
        .toLocalDate()
        .let { if (includeNextDay) it.plusDays(1) else it }

    return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}

private fun dateToUtcMillis(date: LocalDate): Long =
    date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

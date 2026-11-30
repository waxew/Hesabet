package com.waxew.hesabet.ui.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.waxew.hesabet.data.repository.AccountManagementRepository
import com.waxew.hesabet.data.repository.ArchiveAccountResult
import com.waxew.hesabet.data.repository.SaveAccountResult
import com.waxew.hesabet.domain.model.AccountDraft
import com.waxew.hesabet.domain.model.AccountValidationError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccountManagementUiState(
    val bookId: String? = null,
    val isSaving: Boolean = false,
    val message: String? = null
)

class AccountManagementViewModel(
    private val repository: AccountManagementRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AccountManagementUiState())
    val uiState = _uiState.asStateFlow()

    fun selectBook(bookId: String) {
        if (_uiState.value.bookId == bookId) return
        _uiState.update { it.copy(bookId = bookId, message = null) }
    }

    fun saveAccount(accountId: String?, draft: AccountDraft) {
        val bookId = _uiState.value.bookId ?: return
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                when (val result = repository.saveAccount(bookId, accountId, draft)) {
                    is SaveAccountResult.Saved -> _uiState.update {
                        it.copy(
                            isSaving = false,
                            message = if (accountId == null) "سرفصل جدید ایجاد شد." else "سرفصل به‌روزرسانی شد."
                        )
                    }
                    is SaveAccountResult.Rejected -> _uiState.update {
                        it.copy(isSaving = false, message = result.reason.toPersianMessage())
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(isSaving = false, message = "ذخیره سرفصل انجام نشد؛ دوباره تلاش کن.")
                }
            }
        }
    }

    fun archiveAccount(accountId: String) {
        val bookId = _uiState.value.bookId ?: return
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                when (val result = repository.archiveAccount(bookId, accountId)) {
                    ArchiveAccountResult.Archived -> _uiState.update {
                        it.copy(isSaving = false, message = "سرفصل بایگانی شد.")
                    }
                    is ArchiveAccountResult.Rejected -> _uiState.update {
                        it.copy(isSaving = false, message = result.reason.toPersianMessage())
                    }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false, message = "بایگانی سرفصل انجام نشد.") }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun AccountValidationError.toPersianMessage(): String = when (this) {
        AccountValidationError.EMPTY_CODE -> "کد حساب را وارد کن."
        AccountValidationError.INVALID_CODE -> "کد حساب فقط باید شامل رقم باشد."
        AccountValidationError.CODE_TOO_LONG -> "کد حساب نباید بیشتر از ۱۲ رقم باشد."
        AccountValidationError.EMPTY_NAME -> "عنوان حساب را وارد کن."
        AccountValidationError.NAME_TOO_LONG -> "عنوان حساب نباید بیشتر از ۸۰ نویسه باشد."
        AccountValidationError.INVALID_TYPE -> "نوع حساب معتبر نیست."
        AccountValidationError.INVALID_NORMAL_BALANCE -> "ماهیت حساب معتبر نیست."
        AccountValidationError.ACCOUNT_CODE_EXISTS -> "این کد در دفتر فعلی قبلاً استفاده شده است."
        AccountValidationError.ACCOUNT_NOT_FOUND -> "حساب موردنظر پیدا نشد."
        AccountValidationError.SYSTEM_ACCOUNT_IMMUTABLE -> "حساب سیستمی قابل ویرایش یا بایگانی نیست."
        AccountValidationError.PARENT_NOT_FOUND -> "حساب مادر پیدا نشد."
        AccountValidationError.PARENT_TYPE_MISMATCH -> "نوع حساب زیرمجموعه باید با حساب مادر یکسان باشد."
        AccountValidationError.PARENT_CANNOT_POST -> "حساب گروهی قابل ثبت مستقیم سند نیست."
        AccountValidationError.PARENT_HAS_POSTINGS -> "حساب مادر سابقه ثبت سند دارد و نمی‌تواند به حساب گروهی تبدیل شود."
        AccountValidationError.MAXIMUM_HIERARCHY_DEPTH -> "در این نسخه حداکثر دو سطح برای کدینگ پشتیبانی می‌شود."
        AccountValidationError.ACCOUNT_HAS_CHILDREN -> "حساب دارای زیرمجموعه است و نمی‌تواند قابل ثبت سند باشد."
        AccountValidationError.ACCOUNT_HAS_BALANCE -> "مانده حساب باید قبل از بایگانی صفر شود."
        AccountValidationError.ACCOUNT_HAS_POSTING_HISTORY -> "ساختار حساب پس از ثبت سند قابل تغییر نیست؛ فقط عنوان را ویرایش کن."
        AccountValidationError.PARENT_REQUIRED_FOR_GROUP -> "حساب گروهی باید در سطح اصلی کدینگ قرار بگیرد."
        AccountValidationError.INVALID_CASH_ACCOUNT_TYPE -> "حساب نقدی باید از نوع دارایی و قابل ثبت سند باشد."
    }

    class Factory(
        private val repository: AccountManagementRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(AccountManagementViewModel::class.java)) {
                return AccountManagementViewModel(repository) as T
            }
            throw IllegalArgumentException("مدل نمایشی ناشناخته است.")
        }
    }
}

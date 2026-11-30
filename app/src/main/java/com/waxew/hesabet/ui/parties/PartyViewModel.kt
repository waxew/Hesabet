package com.waxew.hesabet.ui.parties

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.waxew.hesabet.data.repository.PartyRepository
import com.waxew.hesabet.data.repository.PartySaveError
import com.waxew.hesabet.data.repository.SavePartyResult
import com.waxew.hesabet.domain.model.PartyDraft
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PartyViewModel(private val repository: PartyRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PartyUiState())
    val uiState = _uiState.asStateFlow()
    private var partiesJob: Job? = null
    private var entriesJob: Job? = null

    fun selectBook(bookId: String) {
        if (_uiState.value.bookId == bookId && partiesJob?.isActive == true) return
        partiesJob?.cancel()
        entriesJob?.cancel()
        _uiState.update {
            it.copy(
                bookId = bookId, isLoading = true, parties = emptyList(),
                selectedPartyId = null, selectedPartyEntries = emptyList(), searchQuery = ""
            )
        }
        partiesJob = viewModelScope.launch {
            try {
                repository.observeParties(bookId).collect { parties ->
                    _uiState.update { it.copy(isLoading = false, parties = parties) }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false, message = "بارگذاری طرف‌حساب‌ها انجام نشد.") }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectParty(partyId: String) {
        val bookId = _uiState.value.bookId ?: return
        entriesJob?.cancel()
        _uiState.update { it.copy(selectedPartyId = partyId, selectedPartyEntries = emptyList()) }
        entriesJob = viewModelScope.launch {
            try {
                repository.observeEntries(bookId, partyId).collect { entries ->
                    _uiState.update {
                        if (it.selectedPartyId == partyId) it.copy(selectedPartyEntries = entries) else it
                    }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(message = "گردش مالی این طرف‌حساب بارگذاری نشد.") }
            }
        }
    }

    fun closePartyDetails() {
        entriesJob?.cancel()
        _uiState.update { it.copy(selectedPartyId = null, selectedPartyEntries = emptyList()) }
    }

    fun saveParty(partyId: String?, draft: PartyDraft) {
        val bookId = _uiState.value.bookId ?: return
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                when (val result = repository.saveParty(bookId, partyId, draft)) {
                    is SavePartyResult.Saved -> {
                        _uiState.update {
                            it.copy(
                                isSaving = false,
                                selectedPartyId = result.partyId,
                                message = "اطلاعات " + draft.displayName.trim() + " ذخیره شد."
                            )
                        }
                        selectParty(result.partyId)
                    }
                    is SavePartyResult.Rejected -> _uiState.update {
                        it.copy(isSaving = false, message = result.reason.toPersianMessage())
                    }
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(isSaving = false, message = "ذخیره طرف‌حساب انجام نشد؛ دوباره تلاش کن.") }
            }
        }
    }

    fun archiveParty(partyId: String) {
        val bookId = _uiState.value.bookId ?: return
        viewModelScope.launch {
            try {
                val archived = repository.archiveParty(bookId, partyId)
                closePartyDetails()
                _uiState.update {
                    it.copy(message = if (archived) "طرف‌حساب بایگانی شد." else "طرف‌حساب پیدا نشد.")
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(message = "بایگانی طرف‌حساب انجام نشد.") }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun PartySaveError.toPersianMessage(): String = when (this) {
        PartySaveError.EMPTY_NAME -> "نام طرف‌حساب را وارد کن."
        PartySaveError.NAME_TOO_LONG -> "نام نباید بیشتر از ۱۰۰ نویسه باشد."
        PartySaveError.INVALID_KIND -> "نوع طرف‌حساب معتبر نیست."
        PartySaveError.PHONE_TOO_LONG -> "شماره تماس بیش از حد طولانی است."
        PartySaveError.EMAIL_INVALID -> "قالب ایمیل معتبر نیست."
        PartySaveError.NATIONAL_ID_TOO_LONG -> "شناسه ملی بیش از حد طولانی است."
        PartySaveError.PARTY_NOT_FOUND -> "طرف‌حساب برای ویرایش پیدا نشد."
    }

    class Factory(private val repository: PartyRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(PartyViewModel::class.java)) return PartyViewModel(repository) as T
            throw IllegalArgumentException("مدل نمایشی ناشناخته است.")
        }
    }
}

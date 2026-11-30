package com.waxew.hesabet.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.waxew.hesabet.data.repository.BookCreationError
import com.waxew.hesabet.data.repository.BookRepository
import com.waxew.hesabet.data.repository.CreateBookResult
import com.waxew.hesabet.domain.model.BookType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: BookRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val profile = repository.ensureLocalProfile()
                repository.observeActiveBooks(profile.profileId).collect { books ->
                    _uiState.update { current ->
                        val selectedId = current.selectedBookId
                            ?.takeIf { id -> books.any { it.bookId == id } }
                            ?: books.firstOrNull()?.bookId
                        current.copy(
                            isLoading = false,
                            books = books,
                            selectedBookId = selectedId
                        )
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        message = "بارگذاری اطلاعات محلی انجام نشد. دوباره برنامه را باز کن."
                    )
                }
            }
        }
    }

    fun selectBook(bookId: String) {
        _uiState.update { it.copy(selectedBookId = bookId) }
    }

    fun createBook(name: String, type: BookType, baseMoneyUnit: String) {
        viewModelScope.launch {
            try {
                when (val result = repository.createBook(name, type, baseMoneyUnit)) {
                    is CreateBookResult.Created -> _uiState.update {
                        it.copy(
                            selectedBookId = result.book.bookId,
                            message = "دفتر «" + result.book.name + "» ساخته شد."
                        )
                    }
                    is CreateBookResult.Rejected -> _uiState.update {
                        it.copy(message = result.reason.toPersianMessage())
                    }
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(message = "ذخیره دفتر انجام نشد. دوباره تلاش کن.")
                }
            }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    private fun BookCreationError.toPersianMessage(): String =
        when (this) {
            BookCreationError.EMPTY_NAME -> "نام دفتر را وارد کن."
            BookCreationError.NAME_TOO_LONG -> "نام دفتر نباید بیشتر از ۶۰ نویسه باشد."
            BookCreationError.INVALID_NAME -> "نام دفتر دارای نویسه نامعتبر است."
            BookCreationError.DUPLICATE_NAME -> "دفتر فعالی با این نام وجود دارد."
        }

    class Factory(
        private val repository: BookRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                return HomeViewModel(repository) as T
            }
            throw IllegalArgumentException("مدل نمایشی ناشناخته است.")
        }
    }
}

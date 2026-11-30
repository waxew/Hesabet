package com.waxew.hesabet.ui.home

import com.waxew.hesabet.data.local.BookEntity

data class HomeUiState(
    val isLoading: Boolean = true,
    val books: List<BookEntity> = emptyList(),
    val selectedBookId: String? = null,
    val message: String? = null
)

package com.waxew.hesabet.data.repository

import com.waxew.hesabet.data.local.BookDao
import com.waxew.hesabet.data.local.BookEntity
import com.waxew.hesabet.data.local.LocalProfileDao
import com.waxew.hesabet.data.local.LocalProfileEntity
import com.waxew.hesabet.domain.model.BookType
import com.waxew.hesabet.domain.validation.BookNameValidationError
import com.waxew.hesabet.domain.validation.BookNameValidator
import java.util.UUID

sealed interface CreateBookResult {
    data class Created(val book: BookEntity) : CreateBookResult
    data class Rejected(val reason: BookCreationError) : CreateBookResult
}

enum class BookCreationError {
    EMPTY_NAME,
    NAME_TOO_LONG,
    INVALID_NAME,
    DUPLICATE_NAME
}

class BookRepository(
    private val localProfileDao: LocalProfileDao,
    private val bookDao: BookDao
) {
    suspend fun ensureLocalProfile(): LocalProfileEntity {
        val current = localProfileDao.getLocalProfile()
        if (current != null) return current

        localProfileDao.insertIfMissing(
            LocalProfileEntity(
                profileId = UUID.randomUUID().toString(),
                createdAt = System.currentTimeMillis()
            )
        )

        return checkNotNull(localProfileDao.getLocalProfile()) {
            "پروفایل محلی برنامه ایجاد نشد."
        }
    }

    suspend fun createBook(
        name: String,
        type: BookType,
        baseMoneyUnit: String
    ): CreateBookResult {
        val validationError = BookNameValidator.validate(name)
        if (validationError != null) {
            return CreateBookResult.Rejected(validationError.toCreationError())
        }

        val normalizedName = name.trim()
        val profile = ensureLocalProfile()
        if (bookDao.existsActiveBook(profile.profileId, normalizedName)) {
            return CreateBookResult.Rejected(BookCreationError.DUPLICATE_NAME)
        }

        val now = System.currentTimeMillis()
        val book = BookEntity(
            bookId = UUID.randomUUID().toString(),
            ownerProfileId = profile.profileId,
            name = normalizedName,
            typeCode = type.code,
            baseMoneyUnit = baseMoneyUnit,
            createdAt = now,
            updatedAt = now
        )
        bookDao.insert(book)
        return CreateBookResult.Created(book)
    }

    fun observeActiveBooks(profileId: String) =
        bookDao.observeActiveBooks(profileId)

    suspend fun archiveBook(bookId: String) {
        bookDao.archiveBook(bookId, System.currentTimeMillis())
    }

    private fun BookNameValidationError.toCreationError(): BookCreationError =
        when (this) {
            BookNameValidationError.EMPTY -> BookCreationError.EMPTY_NAME
            BookNameValidationError.TOO_LONG -> BookCreationError.NAME_TOO_LONG
            BookNameValidationError.CONTROL_CHARACTER -> BookCreationError.INVALID_NAME
        }
}

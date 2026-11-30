package com.waxew.hesabet.data.repository

import androidx.room.withTransaction
import com.waxew.hesabet.data.local.AccountDao
import com.waxew.hesabet.data.local.AccountEntity
import com.waxew.hesabet.data.local.AccountBalanceRow
import com.waxew.hesabet.data.local.HesabetDatabase
import com.waxew.hesabet.domain.model.AccountDraft
import com.waxew.hesabet.domain.model.AccountValidationError
import java.util.UUID
import kotlinx.coroutines.flow.Flow

sealed interface SaveAccountResult {
    data class Saved(val accountId: String) : SaveAccountResult
    data class Rejected(val reason: AccountValidationError) : SaveAccountResult
}

sealed interface ArchiveAccountResult {
    data object Archived : ArchiveAccountResult
    data class Rejected(val reason: AccountValidationError) : ArchiveAccountResult
}

class AccountManagementRepository(
    private val database: HesabetDatabase,
    private val accountDao: AccountDao
) {
    fun observeAccounts(bookId: String): Flow<List<AccountBalanceRow>> =
        accountDao.observeBalances(bookId)

    suspend fun saveAccount(
        bookId: String,
        accountId: String?,
        draft: AccountDraft
    ): SaveAccountResult {
        val normalizedCode = normalizeDigits(draft.code).filterNot { it.isWhitespace() }
        val normalizedName = draft.name.trim()

        val validation = when {
            normalizedCode.isBlank() -> AccountValidationError.EMPTY_CODE
            !normalizedCode.all { it in '0'..'9' } -> AccountValidationError.INVALID_CODE
            normalizedCode.length > 12 -> AccountValidationError.CODE_TOO_LONG
            normalizedName.isBlank() -> AccountValidationError.EMPTY_NAME
            normalizedName.length > 80 -> AccountValidationError.NAME_TOO_LONG
            draft.typeCode !in ACCOUNT_TYPES -> AccountValidationError.INVALID_TYPE
            draft.normalBalance !in NORMAL_BALANCES -> AccountValidationError.INVALID_NORMAL_BALANCE
            draft.isCashAccount && (draft.typeCode != "ASSET" || !draft.allowPosting) ->
                AccountValidationError.INVALID_CASH_ACCOUNT_TYPE
            !draft.allowPosting && draft.parentAccountId != null ->
                AccountValidationError.PARENT_REQUIRED_FOR_GROUP
            else -> null
        }
        if (validation != null) return SaveAccountResult.Rejected(validation)

        return database.withTransaction {
            val existing = accountId?.let { accountDao.findById(bookId, it) }
            if (accountId != null && existing == null) {
                return@withTransaction SaveAccountResult.Rejected(AccountValidationError.ACCOUNT_NOT_FOUND)
            }
            if (existing?.isSystem == true) {
                return@withTransaction SaveAccountResult.Rejected(AccountValidationError.SYSTEM_ACCOUNT_IMMUTABLE)
            }

            val duplicate = accountDao.findByCode(bookId, normalizedCode)
            if (duplicate != null && duplicate.accountId != existing?.accountId) {
                return@withTransaction SaveAccountResult.Rejected(AccountValidationError.ACCOUNT_CODE_EXISTS)
            }

            val hasHistory = existing?.let { accountDao.countJournalLines(it.accountId) > 0 } ?: false
            if (hasHistory && existing != null) {
                val structuralChange =
                    existing.code != normalizedCode ||
                    existing.typeCode != draft.typeCode ||
                    existing.normalBalance != draft.normalBalance ||
                    existing.parentAccountId != draft.parentAccountId ||
                    existing.allowPosting != draft.allowPosting ||
                    existing.isCashAccount != draft.isCashAccount
                if (structuralChange) {
                    return@withTransaction SaveAccountResult.Rejected(
                        AccountValidationError.ACCOUNT_HAS_POSTING_HISTORY
                    )
                }
            }

            val parent = draft.parentAccountId?.let { parentId ->
                if (parentId == existing?.accountId) {
                    return@withTransaction SaveAccountResult.Rejected(AccountValidationError.MAXIMUM_HIERARCHY_DEPTH)
                }
                accountDao.findById(bookId, parentId)
                    ?: return@withTransaction SaveAccountResult.Rejected(AccountValidationError.PARENT_NOT_FOUND)
            }

            if (parent != null) {
                if (parent.isSystem) {
                    return@withTransaction SaveAccountResult.Rejected(AccountValidationError.PARENT_CANNOT_POST)
                }
                if (parent.typeCode != draft.typeCode) {
                    return@withTransaction SaveAccountResult.Rejected(AccountValidationError.PARENT_TYPE_MISMATCH)
                }
                // برای ساده و قابل‌پیش‌بینی ماندن درخت کدینگ، در این نسخه فقط دو سطح پشتیبانی می‌شود.
                if (parent.parentAccountId != null) {
                    return@withTransaction SaveAccountResult.Rejected(AccountValidationError.MAXIMUM_HIERARCHY_DEPTH)
                }
                if (parent.allowPosting) {
                    val parentHasHistory = accountDao.countJournalLines(parent.accountId) > 0
                    if (parentHasHistory) {
                        return@withTransaction SaveAccountResult.Rejected(AccountValidationError.PARENT_HAS_POSTINGS)
                    }
                }
                if (draft.allowPosting.not()) {
                    return@withTransaction SaveAccountResult.Rejected(AccountValidationError.PARENT_CANNOT_POST)
                }
            }

            val existingChildren = existing?.let {
                accountDao.countChildren(bookId, it.accountId)
            } ?: 0
            if (draft.allowPosting && existingChildren > 0) {
                return@withTransaction SaveAccountResult.Rejected(AccountValidationError.ACCOUNT_HAS_CHILDREN)
            }
            if (existingChildren > 0 && existing != null &&
                (existing.typeCode != draft.typeCode || existing.normalBalance != draft.normalBalance)
            ) {
                return@withTransaction SaveAccountResult.Rejected(AccountValidationError.ACCOUNT_HAS_CHILDREN)
            }

            if (existingChildren > 0 && existing?.parentAccountId != draft.parentAccountId) {
                return@withTransaction SaveAccountResult.Rejected(
                    AccountValidationError.MAXIMUM_HIERARCHY_DEPTH
                )
            }

            val id = existing?.accountId ?: UUID.randomUUID().toString()
            val entity = AccountEntity(
                accountId = id,
                bookId = bookId,
                code = normalizedCode,
                name = normalizedName,
                typeCode = draft.typeCode,
                normalBalance = draft.normalBalance,
                sortOrder = existing?.sortOrder ?: accountDao.nextSortOrder(bookId),
                isSystem = false,
                isArchived = false,
                parentAccountId = draft.parentAccountId,
                allowPosting = draft.allowPosting,
                isCashAccount = draft.isCashAccount
            )

            if (existing == null) {
                accountDao.insert(entity)
            } else {
                accountDao.update(entity)
            }

            if (parent != null && parent.allowPosting) {
                accountDao.update(parent.copy(allowPosting = false))
            }

            if (existing?.parentAccountId != null &&
                existing.parentAccountId != draft.parentAccountId
            ) {
                val previousParent = accountDao.findById(bookId, existing.parentAccountId)
                if (previousParent != null &&
                    accountDao.countChildren(bookId, previousParent.accountId) == 0
                ) {
                    accountDao.update(previousParent.copy(allowPosting = true))
                }
            }

            SaveAccountResult.Saved(id)
        }
    }

    suspend fun archiveAccount(bookId: String, accountId: String): ArchiveAccountResult =
        database.withTransaction {
            val account = accountDao.findById(bookId, accountId)
                ?: return@withTransaction ArchiveAccountResult.Rejected(AccountValidationError.ACCOUNT_NOT_FOUND)

            if (account.isSystem) {
                return@withTransaction ArchiveAccountResult.Rejected(AccountValidationError.SYSTEM_ACCOUNT_IMMUTABLE)
            }
            if (accountDao.countChildren(bookId, accountId) > 0) {
                return@withTransaction ArchiveAccountResult.Rejected(AccountValidationError.ACCOUNT_HAS_CHILDREN)
            }

            val net = accountDao.netDebitMinusCredit(accountId)
            if (net != 0L) {
                return@withTransaction ArchiveAccountResult.Rejected(AccountValidationError.ACCOUNT_HAS_BALANCE)
            }

            val changed = accountDao.archive(bookId, accountId)
            if (changed == 0) {
                return@withTransaction ArchiveAccountResult.Rejected(AccountValidationError.ACCOUNT_NOT_FOUND)
            }

            account.parentAccountId?.let { parentId ->
                val parent = accountDao.findById(bookId, parentId)
                if (parent != null && accountDao.countChildren(bookId, parentId) == 0) {
                    accountDao.update(parent.copy(allowPosting = true))
                }
            }
            ArchiveAccountResult.Archived
        }

    suspend fun restoreAccount(bookId: String, accountId: String): Boolean =
        database.withTransaction {
            val archived = accountDao.restore(bookId, accountId) > 0
            if (archived) {
                val account = accountDao.findById(bookId, accountId)
                account?.parentAccountId?.let { parentId ->
                    val parent = accountDao.findById(bookId, parentId)
                    if (parent != null && parent.allowPosting) {
                        accountDao.update(parent.copy(allowPosting = false))
                    }
                }
            }
            archived
        }

    private fun normalizeDigits(value: String): String = buildString {
        value.forEach { char ->
            when (char) {
                in '۰'..'۹' -> append(('0'.code + char.code - '۰'.code).toChar())
                in '٠'..'٩' -> append(('0'.code + char.code - '٠'.code).toChar())
                else -> append(char)
            }
        }
    }

    companion object {
        private val ACCOUNT_TYPES = setOf("ASSET", "LIABILITY", "EQUITY", "INCOME", "EXPENSE")
        private val NORMAL_BALANCES = setOf("DEBIT", "CREDIT")
    }
}

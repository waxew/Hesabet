package com.waxew.hesabet.data.repository

import androidx.room.withTransaction
import com.waxew.hesabet.data.local.AccountBalanceRow
import com.waxew.hesabet.data.local.AccountDao
import com.waxew.hesabet.data.local.AccountEntity
import com.waxew.hesabet.data.local.HesabetDatabase
import com.waxew.hesabet.data.local.JournalEntryDao
import com.waxew.hesabet.data.local.JournalEntryEntity
import com.waxew.hesabet.data.local.JournalEntryPartyDao
import com.waxew.hesabet.data.local.JournalEntryPartyEntity
import com.waxew.hesabet.data.local.JournalLineDao
import com.waxew.hesabet.data.local.JournalLineEntity
import com.waxew.hesabet.data.local.PartyDao
import com.waxew.hesabet.domain.model.FinancialEntryType
import com.waxew.hesabet.domain.model.JournalLineDraft
import com.waxew.hesabet.domain.validation.JournalEntryValidator
import java.util.UUID
import kotlinx.coroutines.flow.Flow

sealed interface CreateEntryResult {
    data class Created(val entry: JournalEntryEntity) : CreateEntryResult
    data class Rejected(val reason: EntryCreationError) : CreateEntryResult
}

enum class EntryCreationError {
    INVALID_AMOUNT, EMPTY_TITLE, ACCOUNT_NOT_FOUND, INVALID_ACCOUNT_TYPE,
    SAME_TRANSFER_ACCOUNT, SYSTEM_ACCOUNT_MISSING, PARTY_NOT_FOUND,
    PARTY_NOT_ALLOWED, INVALID_ENTRY_TYPE, INVALID_JOURNAL
}

class LedgerRepository(
    private val database: HesabetDatabase,
    private val accountDao: AccountDao,
    private val journalEntryDao: JournalEntryDao,
    private val journalLineDao: JournalLineDao,
    private val partyDao: PartyDao,
    private val journalEntryPartyDao: JournalEntryPartyDao
) {
    suspend fun ensureDefaultAccounts(bookId: String) {
        val defaults = listOf(
            defaultAccount(bookId, "1001", "صندوق نقدی", "ASSET", "DEBIT", 10),
            defaultAccount(bookId, "1002", "حساب بانکی", "ASSET", "DEBIT", 20),
            defaultAccount(bookId, "1003", "کیف پول", "ASSET", "DEBIT", 30),
            defaultAccount(bookId, "3001", "سرمایه اولیه", "EQUITY", "CREDIT", 40),
            defaultAccount(bookId, "4001", "درآمد", "INCOME", "CREDIT", 50),
            defaultAccount(bookId, "5001", "هزینه", "EXPENSE", "DEBIT", 60),
            defaultAccount(bookId, "1101", "مطالبات از اشخاص", "ASSET", "DEBIT", 70),
            defaultAccount(bookId, "2001", "بدهی به اشخاص", "LIABILITY", "CREDIT", 80)
        )
        database.withTransaction { accountDao.insertAll(defaults) }
    }

    fun observeAccountBalances(bookId: String): Flow<List<AccountBalanceRow>> =
        accountDao.observeBalances(bookId)

    fun observeRecentEntries(bookId: String): Flow<List<JournalEntryEntity>> =
        journalEntryDao.observeRecent(bookId)

    fun observeCashFlowSummary(bookId: String): Flow<com.waxew.hesabet.data.local.CashFlowSummary> =
        journalEntryDao.observeCashFlowSummary(bookId)

    suspend fun createEntry(
        bookId: String,
        type: FinancialEntryType,
        title: String,
        amount: Long,
        primaryAccountId: String,
        secondaryAccountId: String? = null,
        description: String = "",
        partyId: String? = null
    ): CreateEntryResult = database.withTransaction {
        val normalizedTitle = title.trim()
        if (normalizedTitle.isEmpty()) {
            return@withTransaction CreateEntryResult.Rejected(EntryCreationError.EMPTY_TITLE)
        }
        if (amount <= 0L) {
            return@withTransaction CreateEntryResult.Rejected(EntryCreationError.INVALID_AMOUNT)
        }
        if (partyId != null) {
            if (type != FinancialEntryType.INCOME && type != FinancialEntryType.EXPENSE) {
                return@withTransaction CreateEntryResult.Rejected(EntryCreationError.PARTY_NOT_ALLOWED)
            }
            if (partyDao.findById(bookId, partyId) == null) {
                return@withTransaction CreateEntryResult.Rejected(EntryCreationError.PARTY_NOT_FOUND)
            }
        }

        val primaryAccount = accountDao.findById(bookId, primaryAccountId)
            ?: return@withTransaction CreateEntryResult.Rejected(EntryCreationError.ACCOUNT_NOT_FOUND)

        val lines = when (type) {
            FinancialEntryType.INCOME -> {
                if (!primaryAccount.isCashAccount()) {
                    return@withTransaction CreateEntryResult.Rejected(EntryCreationError.INVALID_ACCOUNT_TYPE)
                }
                val incomeAccount = accountDao.findByCode(bookId, "4001")
                    ?: return@withTransaction CreateEntryResult.Rejected(EntryCreationError.SYSTEM_ACCOUNT_MISSING)
                listOf(
                    JournalLineDraft(primaryAccount.accountId, amount, 0L),
                    JournalLineDraft(incomeAccount.accountId, 0L, amount)
                )
            }
            FinancialEntryType.EXPENSE -> {
                if (!primaryAccount.isCashAccount()) {
                    return@withTransaction CreateEntryResult.Rejected(EntryCreationError.INVALID_ACCOUNT_TYPE)
                }
                val expenseAccount = accountDao.findByCode(bookId, "5001")
                    ?: return@withTransaction CreateEntryResult.Rejected(EntryCreationError.SYSTEM_ACCOUNT_MISSING)
                listOf(
                    JournalLineDraft(expenseAccount.accountId, amount, 0L),
                    JournalLineDraft(primaryAccount.accountId, 0L, amount)
                )
            }
            FinancialEntryType.OPENING -> {
                if (!primaryAccount.isCashAccount()) {
                    return@withTransaction CreateEntryResult.Rejected(EntryCreationError.INVALID_ACCOUNT_TYPE)
                }
                val equityAccount = accountDao.findByCode(bookId, "3001")
                    ?: return@withTransaction CreateEntryResult.Rejected(EntryCreationError.SYSTEM_ACCOUNT_MISSING)
                listOf(
                    JournalLineDraft(primaryAccount.accountId, amount, 0L),
                    JournalLineDraft(equityAccount.accountId, 0L, amount)
                )
            }
            FinancialEntryType.TRANSFER -> {
                val secondaryId = secondaryAccountId
                    ?: return@withTransaction CreateEntryResult.Rejected(EntryCreationError.ACCOUNT_NOT_FOUND)
                if (!primaryAccount.isCashAccount()) {
                    return@withTransaction CreateEntryResult.Rejected(EntryCreationError.INVALID_ACCOUNT_TYPE)
                }
                if (primaryAccount.accountId == secondaryId) {
                    return@withTransaction CreateEntryResult.Rejected(EntryCreationError.SAME_TRANSFER_ACCOUNT)
                }
                val destination = accountDao.findById(bookId, secondaryId)
                    ?: return@withTransaction CreateEntryResult.Rejected(EntryCreationError.ACCOUNT_NOT_FOUND)
                if (!destination.isCashAccount()) {
                    return@withTransaction CreateEntryResult.Rejected(EntryCreationError.INVALID_ACCOUNT_TYPE)
                }
                listOf(
                    JournalLineDraft(destination.accountId, amount, 0L),
                    JournalLineDraft(primaryAccount.accountId, 0L, amount)
                )
            }
            FinancialEntryType.RECEIVABLE,
            FinancialEntryType.PAYABLE,
            FinancialEntryType.RECEIVABLE_SETTLEMENT,
            FinancialEntryType.PAYABLE_SETTLEMENT -> {
                return@withTransaction CreateEntryResult.Rejected(
                    EntryCreationError.INVALID_ENTRY_TYPE
                )
            }
        }

        if (JournalEntryValidator.validate(lines) != null) {
            return@withTransaction CreateEntryResult.Rejected(EntryCreationError.INVALID_JOURNAL)
        }

        val now = System.currentTimeMillis()
        val entry = JournalEntryEntity(
            entryId = UUID.randomUUID().toString(),
            bookId = bookId,
            title = normalizedTitle,
            description = description.trim(),
            kindCode = type.code,
            amount = amount,
            occurredAt = now,
            createdAt = now
        )
        journalEntryDao.insert(entry)
        journalLineDao.insertAll(
            lines.map { line ->
                JournalLineEntity(
                    lineId = UUID.randomUUID().toString(),
                    entryId = entry.entryId,
                    accountId = line.accountId,
                    debitAmount = line.debitAmount,
                    creditAmount = line.creditAmount
                )
            }
        )
        if (partyId != null) {
            journalEntryPartyDao.insert(
                JournalEntryPartyEntity(entryId = entry.entryId, partyId = partyId)
            )
        }
        CreateEntryResult.Created(entry)
    }

    private fun AccountEntity.isCashAccount(): Boolean =
        typeCode == "ASSET" && code in CASH_ACCOUNT_CODES

    private fun defaultAccount(
        bookId: String,
        code: String,
        name: String,
        typeCode: String,
        normalBalance: String,
        sortOrder: Int
    ) = AccountEntity(
        accountId = "$bookId-$code",
        bookId = bookId,
        code = code,
        name = name,
        typeCode = typeCode,
        normalBalance = normalBalance,
        sortOrder = sortOrder,
        isSystem = true
    )

    companion object {
        private val CASH_ACCOUNT_CODES = setOf("1001", "1002", "1003")
    }
}

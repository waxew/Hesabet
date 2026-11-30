package com.waxew.hesabet.data.repository

import androidx.room.withTransaction
import com.waxew.hesabet.data.local.AccountDao
import com.waxew.hesabet.data.local.AccountEntity
import com.waxew.hesabet.data.local.HesabetDatabase
import com.waxew.hesabet.data.local.JournalEntryDao
import com.waxew.hesabet.data.local.JournalEntryEntity
import com.waxew.hesabet.data.local.JournalEntryPartyDao
import com.waxew.hesabet.data.local.JournalEntryPartyEntity
import com.waxew.hesabet.data.local.JournalLineDao
import com.waxew.hesabet.data.local.JournalLineEntity
import com.waxew.hesabet.data.local.ObligationDao
import com.waxew.hesabet.data.local.ObligationEntity
import com.waxew.hesabet.data.local.ObligationSummaryRow
import com.waxew.hesabet.data.local.PartyDao
import com.waxew.hesabet.data.local.SettlementDao
import com.waxew.hesabet.data.local.SettlementEntity
import com.waxew.hesabet.domain.model.JournalLineDraft
import com.waxew.hesabet.domain.model.ObligationDraft
import com.waxew.hesabet.domain.model.ObligationType
import com.waxew.hesabet.domain.model.SettlementDraft
import com.waxew.hesabet.domain.validation.ObligationValidationError
import com.waxew.hesabet.domain.validation.ObligationValidator
import com.waxew.hesabet.domain.validation.SettlementValidationError
import java.util.UUID
import kotlinx.coroutines.flow.Flow

sealed interface CreateObligationResult {
    data class Created(val obligationId: String) : CreateObligationResult
    data class Rejected(val reason: ObligationCreationError) : CreateObligationResult
}

enum class ObligationCreationError {
    PARTY_NOT_FOUND,
    EMPTY_TITLE,
    TITLE_TOO_LONG,
    INVALID_AMOUNT,
    ACCOUNT_SETUP_FAILED,
    JOURNAL_INVALID
}

sealed interface SettleObligationResult {
    data class Settled(val settlementId: String, val remainingAmount: Long) : SettleObligationResult
    data class Rejected(val reason: SettlementError) : SettleObligationResult
}

enum class SettlementError {
    OBLIGATION_NOT_FOUND,
    ACCOUNT_NOT_FOUND,
    INVALID_ACCOUNT_TYPE,
    INVALID_AMOUNT,
    OVER_SETTLEMENT,
    JOURNAL_INVALID
}

class ObligationRepository(
    private val database: HesabetDatabase,
    private val accountDao: AccountDao,
    private val journalEntryDao: JournalEntryDao,
    private val journalLineDao: JournalLineDao,
    private val journalEntryPartyDao: JournalEntryPartyDao,
    private val partyDao: PartyDao,
    private val obligationDao: ObligationDao,
    private val settlementDao: SettlementDao
) {
    fun observeForBook(bookId: String): Flow<List<ObligationSummaryRow>> =
        obligationDao.observeForBook(bookId)

    fun observeForParty(bookId: String, partyId: String): Flow<List<ObligationSummaryRow>> =
        obligationDao.observeForParty(bookId, partyId)

    fun observeSettlements(obligationId: String): Flow<List<SettlementEntity>> =
        settlementDao.observeForObligation(obligationId)

    suspend fun ensureControlAccounts(bookId: String) {
        val accounts = listOf(
            account(bookId, "1001", "صندوق نقدی", "ASSET", "DEBIT", 10),
            account(bookId, "1002", "حساب بانکی", "ASSET", "DEBIT", 20),
            account(bookId, "1003", "کیف پول", "ASSET", "DEBIT", 30),
            account(bookId, "3001", "سرمایه اولیه", "EQUITY", "CREDIT", 40),
            account(bookId, "4001", "درآمد", "INCOME", "CREDIT", 50),
            account(bookId, "5001", "هزینه", "EXPENSE", "DEBIT", 60),
            account(bookId, "1101", "مطالبات از اشخاص", "ASSET", "DEBIT", 70),
            account(bookId, "2001", "بدهی به اشخاص", "LIABILITY", "CREDIT", 80)
        )
        database.withTransaction { accountDao.insertAll(accounts) }
    }

    suspend fun createObligation(
        bookId: String,
        draft: ObligationDraft
    ): CreateObligationResult {
        val validation = ObligationValidator.validate(draft)
        if (validation != null) {
            return CreateObligationResult.Rejected(validation.toCreationError())
        }

        return database.withTransaction {
            val party = partyDao.findById(bookId, draft.partyId)
                ?: return@withTransaction CreateObligationResult.Rejected(ObligationCreationError.PARTY_NOT_FOUND)

            val type = draft.type
            val controlCode = if (type == ObligationType.RECEIVABLE) "1101" else "2001"
            val controlAccount = accountDao.findByCode(bookId, controlCode)
                ?: return@withTransaction CreateObligationResult.Rejected(ObligationCreationError.ACCOUNT_SETUP_FAILED)

            val counterAccountCode = if (type == ObligationType.RECEIVABLE) "4001" else "5001"
            val counterAccount = accountDao.findByCode(bookId, counterAccountCode)
                ?: return@withTransaction CreateObligationResult.Rejected(ObligationCreationError.ACCOUNT_SETUP_FAILED)

            val expectedControlType = if (type == ObligationType.RECEIVABLE) "ASSET" else "LIABILITY"
            val expectedCounterType = if (type == ObligationType.RECEIVABLE) "INCOME" else "EXPENSE"
            if (controlAccount.typeCode != expectedControlType ||
                counterAccount.typeCode != expectedCounterType
            ) {
                return@withTransaction CreateObligationResult.Rejected(
                    ObligationCreationError.ACCOUNT_SETUP_FAILED
                )
            }

            val lines = if (type == ObligationType.RECEIVABLE) {
                listOf(
                    JournalLineDraft(controlAccount.accountId, draft.amount, 0L),
                    JournalLineDraft(counterAccount.accountId, 0L, draft.amount)
                )
            } else {
                listOf(
                    JournalLineDraft(counterAccount.accountId, draft.amount, 0L),
                    JournalLineDraft(controlAccount.accountId, 0L, draft.amount)
                )
            }

            if (lines.sumOf { it.debitAmount } != lines.sumOf { it.creditAmount }) {
                return@withTransaction CreateObligationResult.Rejected(ObligationCreationError.JOURNAL_INVALID)
            }

            val now = System.currentTimeMillis()
            val entry = JournalEntryEntity(
                entryId = UUID.randomUUID().toString(),
                bookId = bookId,
                title = draft.title.trim(),
                description = draft.description.trim(),
                kindCode = type.creationEntryKind,
                amount = draft.amount,
                occurredAt = now,
                createdAt = now
            )
            val obligation = ObligationEntity(
                obligationId = UUID.randomUUID().toString(),
                bookId = bookId,
                partyId = party.partyId,
                typeCode = type.code,
                title = draft.title.trim(),
                description = draft.description.trim(),
                originalAmount = draft.amount,
                dueAt = draft.dueAt,
                createdAt = now,
                updatedAt = now
            )

            journalEntryDao.insert(entry)
            journalLineDao.insertAll(lines.map { line ->
                JournalLineEntity(
                    lineId = UUID.randomUUID().toString(),
                    entryId = entry.entryId,
                    accountId = line.accountId,
                    debitAmount = line.debitAmount,
                    creditAmount = line.creditAmount
                )
            })
            journalEntryPartyDao.insert(
                JournalEntryPartyEntity(entryId = entry.entryId, partyId = party.partyId)
            )
            obligationDao.insert(obligation)

            CreateObligationResult.Created(obligation.obligationId)
        }
    }

    suspend fun settleObligation(
        bookId: String,
        draft: SettlementDraft
    ): SettleObligationResult {
        val validation = ObligationValidator.validateSettlement(draft)
        if (validation != null) {
            return SettleObligationResult.Rejected(validation.toSettlementError())
        }

        return database.withTransaction {
            val obligation = obligationDao.findById(bookId, draft.obligationId)
                ?: return@withTransaction SettleObligationResult.Rejected(SettlementError.OBLIGATION_NOT_FOUND)
            val type = ObligationType.fromCode(obligation.typeCode)
                ?: return@withTransaction SettleObligationResult.Rejected(SettlementError.OBLIGATION_NOT_FOUND)

            val cashAccount = accountDao.findById(bookId, draft.accountId)
                ?: return@withTransaction SettleObligationResult.Rejected(SettlementError.ACCOUNT_NOT_FOUND)
            if (cashAccount.typeCode != "ASSET" || cashAccount.code !in CASH_ACCOUNT_CODES) {
                return@withTransaction SettleObligationResult.Rejected(SettlementError.INVALID_ACCOUNT_TYPE)
            }

            val alreadySettled = obligationDao.sumSettled(obligation.obligationId)
            val remaining = obligation.originalAmount - alreadySettled
            if (draft.amount > remaining) {
                return@withTransaction SettleObligationResult.Rejected(SettlementError.OVER_SETTLEMENT)
            }

            val controlCode = if (type == ObligationType.RECEIVABLE) "1101" else "2001"
            val controlAccount = accountDao.findByCode(bookId, controlCode)
                ?: return@withTransaction SettleObligationResult.Rejected(SettlementError.ACCOUNT_NOT_FOUND)
            val expectedControlType = if (type == ObligationType.RECEIVABLE) "ASSET" else "LIABILITY"
            if (controlAccount.typeCode != expectedControlType) {
                return@withTransaction SettleObligationResult.Rejected(SettlementError.ACCOUNT_NOT_FOUND)
            }

            val lines = if (type == ObligationType.RECEIVABLE) {
                listOf(
                    JournalLineDraft(cashAccount.accountId, draft.amount, 0L),
                    JournalLineDraft(controlAccount.accountId, 0L, draft.amount)
                )
            } else {
                listOf(
                    JournalLineDraft(controlAccount.accountId, draft.amount, 0L),
                    JournalLineDraft(cashAccount.accountId, 0L, draft.amount)
                )
            }

            val now = System.currentTimeMillis()
            val entry = JournalEntryEntity(
                entryId = UUID.randomUUID().toString(),
                bookId = bookId,
                title = if (type == ObligationType.RECEIVABLE) "وصول طلب: " + obligation.title else "پرداخت بدهی: " + obligation.title,
                description = draft.notes.trim(),
                kindCode = type.settlementEntryKind,
                amount = draft.amount,
                occurredAt = draft.occurredAt,
                createdAt = now
            )
            val settlement = SettlementEntity(
                settlementId = UUID.randomUUID().toString(),
                obligationId = obligation.obligationId,
                journalEntryId = entry.entryId,
                amount = draft.amount,
                occurredAt = draft.occurredAt,
                notes = draft.notes.trim(),
                createdAt = now
            )

            journalEntryDao.insert(entry)
            journalLineDao.insertAll(lines.map { line ->
                JournalLineEntity(
                    lineId = UUID.randomUUID().toString(),
                    entryId = entry.entryId,
                    accountId = line.accountId,
                    debitAmount = line.debitAmount,
                    creditAmount = line.creditAmount
                )
            })
            journalEntryPartyDao.insert(
                JournalEntryPartyEntity(entryId = entry.entryId, partyId = obligation.partyId)
            )
            settlementDao.insert(settlement)
            obligationDao.update(obligation.copy(updatedAt = now))

            SettleObligationResult.Settled(
                settlementId = settlement.settlementId,
                remainingAmount = remaining - draft.amount
            )
        }
    }

    suspend fun archiveObligation(bookId: String, obligationId: String): Boolean {
        if (obligationDao.findById(bookId, obligationId) == null) return false
        return obligationDao.archive(bookId, obligationId, System.currentTimeMillis()) > 0
    }

    private fun ObligationValidationError.toCreationError(): ObligationCreationError =
        when (this) {
            ObligationValidationError.PARTY_REQUIRED -> ObligationCreationError.PARTY_NOT_FOUND
            ObligationValidationError.EMPTY_TITLE -> ObligationCreationError.EMPTY_TITLE
            ObligationValidationError.TITLE_TOO_LONG -> ObligationCreationError.TITLE_TOO_LONG
            ObligationValidationError.INVALID_AMOUNT -> ObligationCreationError.INVALID_AMOUNT
        }

    private fun SettlementValidationError.toSettlementError(): SettlementError =
        when (this) {
            SettlementValidationError.OBLIGATION_REQUIRED -> SettlementError.OBLIGATION_NOT_FOUND
            SettlementValidationError.ACCOUNT_REQUIRED -> SettlementError.ACCOUNT_NOT_FOUND
            SettlementValidationError.INVALID_AMOUNT -> SettlementError.INVALID_AMOUNT
        }

    private fun account(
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

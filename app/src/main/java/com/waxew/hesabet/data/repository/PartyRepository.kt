package com.waxew.hesabet.data.repository

import androidx.room.withTransaction
import com.waxew.hesabet.data.local.HesabetDatabase
import com.waxew.hesabet.data.local.JournalEntryEntity
import com.waxew.hesabet.data.local.PartyDao
import com.waxew.hesabet.data.local.PartyEntity
import com.waxew.hesabet.data.local.PartyRoleDao
import com.waxew.hesabet.data.local.PartyRoleEntity
import com.waxew.hesabet.data.local.PartySummaryRow
import com.waxew.hesabet.domain.model.PartyDraft
import com.waxew.hesabet.domain.validation.PartyValidationError
import com.waxew.hesabet.domain.validation.PartyValidator
import java.util.UUID
import kotlinx.coroutines.flow.Flow

sealed interface SavePartyResult {
    data class Saved(val partyId: String) : SavePartyResult
    data class Rejected(val reason: PartySaveError) : SavePartyResult
}

enum class PartySaveError {
    EMPTY_NAME, NAME_TOO_LONG, INVALID_KIND, PHONE_TOO_LONG,
    EMAIL_INVALID, NATIONAL_ID_TOO_LONG, PARTY_NOT_FOUND
}

class PartyRepository(
    private val database: HesabetDatabase,
    private val partyDao: PartyDao,
    private val partyRoleDao: PartyRoleDao
) {
    fun observeParties(bookId: String): Flow<List<PartySummaryRow>> =
        partyDao.observeActiveParties(bookId)

    fun observeEntries(bookId: String, partyId: String): Flow<List<JournalEntryEntity>> =
        partyDao.observeEntriesForParty(bookId, partyId)

    suspend fun saveParty(bookId: String, partyId: String?, draft: PartyDraft): SavePartyResult {
        val validationError = PartyValidator.validate(draft)
        if (validationError != null) return SavePartyResult.Rejected(validationError.toSaveError())

        return database.withTransaction {
            val now = System.currentTimeMillis()
            val existing = partyId?.let { partyDao.findById(bookId, it) }
            if (partyId != null && existing == null) {
                return@withTransaction SavePartyResult.Rejected(PartySaveError.PARTY_NOT_FOUND)
            }

            val id = existing?.partyId ?: UUID.randomUUID().toString()
            val party = PartyEntity(
                partyId = id,
                bookId = bookId,
                displayName = draft.displayName.trim(),
                kindCode = draft.kindCode,
                phone = draft.phone.trim(),
                alternatePhone = draft.alternatePhone.trim(),
                email = draft.email.trim(),
                address = draft.address.trim(),
                nationalId = draft.nationalId.trim(),
                companyRegistrationNumber = draft.companyRegistrationNumber.trim(),
                notes = draft.notes.trim(),
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
                isArchived = false
            )

            if (existing == null) partyDao.insert(party) else {
                partyDao.update(party)
                partyRoleDao.deleteForParty(id)
            }

            val roles = draft.roles.distinct().map { PartyRoleEntity(id, it.code) }
            if (roles.isNotEmpty()) partyRoleDao.insertAll(roles)
            SavePartyResult.Saved(id)
        }
    }

    suspend fun archiveParty(bookId: String, partyId: String): Boolean =
        partyDao.archive(bookId, partyId, System.currentTimeMillis()) > 0

    private fun PartyValidationError.toSaveError(): PartySaveError = when (this) {
        PartyValidationError.EMPTY_NAME -> PartySaveError.EMPTY_NAME
        PartyValidationError.NAME_TOO_LONG -> PartySaveError.NAME_TOO_LONG
        PartyValidationError.INVALID_KIND -> PartySaveError.INVALID_KIND
        PartyValidationError.PHONE_TOO_LONG -> PartySaveError.PHONE_TOO_LONG
        PartyValidationError.EMAIL_INVALID -> PartySaveError.EMAIL_INVALID
        PartyValidationError.NATIONAL_ID_TOO_LONG -> PartySaveError.NATIONAL_ID_TOO_LONG
    }
}

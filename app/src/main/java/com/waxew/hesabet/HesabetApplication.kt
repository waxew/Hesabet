package com.waxew.hesabet

import android.app.Application
import androidx.room.Room
import com.waxew.hesabet.data.local.HesabetDatabase
import com.waxew.hesabet.data.repository.BookRepository
import com.waxew.hesabet.data.repository.LedgerRepository
import com.waxew.hesabet.data.repository.PartyRepository

class HesabetApplication : Application() {
    val database: HesabetDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            HesabetDatabase::class.java,
            "hesabet-local.db"
        )
            .addMigrations(
                HesabetDatabase.MIGRATION_1_2,
                HesabetDatabase.MIGRATION_2_3
            )
            .build()
    }

    val bookRepository: BookRepository by lazy {
        BookRepository(database.localProfileDao(), database.bookDao())
    }

    val ledgerRepository: LedgerRepository by lazy {
        LedgerRepository(
            database = database,
            accountDao = database.accountDao(),
            journalEntryDao = database.journalEntryDao(),
            journalLineDao = database.journalLineDao(),
            partyDao = database.partyDao(),
            journalEntryPartyDao = database.journalEntryPartyDao()
        )
    }

    val partyRepository: PartyRepository by lazy {
        PartyRepository(
            database = database,
            partyDao = database.partyDao(),
            partyRoleDao = database.partyRoleDao()
        )
    }
}

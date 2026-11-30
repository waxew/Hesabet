package com.waxew.hesabet

import android.app.Application
import androidx.room.Room
import com.waxew.hesabet.data.local.HesabetDatabase
import com.waxew.hesabet.data.repository.BookRepository
import com.waxew.hesabet.data.repository.AccountManagementRepository
import com.waxew.hesabet.data.repository.FinancialReportRepository
import com.waxew.hesabet.data.repository.LedgerRepository
import com.waxew.hesabet.data.repository.ObligationRepository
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
                HesabetDatabase.MIGRATION_2_3,
                HesabetDatabase.MIGRATION_3_4,
                HesabetDatabase.MIGRATION_4_5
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

    val accountManagementRepository: AccountManagementRepository by lazy {
        AccountManagementRepository(database, database.accountDao())
    }

    val financialReportRepository: FinancialReportRepository by lazy {
        FinancialReportRepository(database.financialReportDao())
    }

    val obligationRepository: ObligationRepository by lazy {
        ObligationRepository(
            database = database,
            accountDao = database.accountDao(),
            journalEntryDao = database.journalEntryDao(),
            journalLineDao = database.journalLineDao(),
            journalEntryPartyDao = database.journalEntryPartyDao(),
            partyDao = database.partyDao(),
            obligationDao = database.obligationDao(),
            settlementDao = database.settlementDao()
        )
    }
}

package com.waxew.hesabet.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        LocalProfileEntity::class,
        BookEntity::class,
        AccountEntity::class,
        JournalEntryEntity::class,
        JournalLineEntity::class,
        PartyEntity::class,
        PartyRoleEntity::class,
        JournalEntryPartyEntity::class,
        ObligationEntity::class,
        SettlementEntity::class
    ],
    version = 5,
    exportSchema = true
)
abstract class HesabetDatabase : RoomDatabase() {
    abstract fun localProfileDao(): LocalProfileDao
    abstract fun bookDao(): BookDao
    abstract fun accountDao(): AccountDao
    abstract fun journalEntryDao(): JournalEntryDao
    abstract fun journalLineDao(): JournalLineDao
    abstract fun partyDao(): PartyDao
    abstract fun partyRoleDao(): PartyRoleDao
    abstract fun journalEntryPartyDao(): JournalEntryPartyDao
    abstract fun obligationDao(): ObligationDao
    abstract fun settlementDao(): SettlementDao
    abstract fun financialReportDao(): FinancialReportDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS accounts (
                        accountId TEXT NOT NULL,
                        bookId TEXT NOT NULL,
                        code TEXT NOT NULL,
                        name TEXT NOT NULL,
                        typeCode TEXT NOT NULL,
                        normalBalance TEXT NOT NULL,
                        sortOrder INTEGER NOT NULL,
                        isSystem INTEGER NOT NULL,
                        isArchived INTEGER NOT NULL,
                        PRIMARY KEY(accountId),
                        FOREIGN KEY(bookId) REFERENCES books(bookId)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_accounts_bookId ON accounts(bookId)")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_accounts_bookId_code ON accounts(bookId, code)")
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS journal_entries (
                        entryId TEXT NOT NULL,
                        bookId TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        kindCode TEXT NOT NULL,
                        amount INTEGER NOT NULL,
                        occurredAt INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        PRIMARY KEY(entryId),
                        FOREIGN KEY(bookId) REFERENCES books(bookId)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_journal_entries_bookId_occurredAt ON journal_entries(bookId, occurredAt)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_journal_entries_createdAt ON journal_entries(createdAt)")
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS journal_lines (
                        lineId TEXT NOT NULL,
                        entryId TEXT NOT NULL,
                        accountId TEXT NOT NULL,
                        debitAmount INTEGER NOT NULL,
                        creditAmount INTEGER NOT NULL,
                        PRIMARY KEY(lineId),
                        FOREIGN KEY(entryId) REFERENCES journal_entries(entryId)
                            ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(accountId) REFERENCES accounts(accountId)
                            ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_journal_lines_entryId ON journal_lines(entryId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_journal_lines_accountId ON journal_lines(accountId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_journal_lines_entryId_accountId ON journal_lines(entryId, accountId)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS parties (
                        partyId TEXT NOT NULL,
                        bookId TEXT NOT NULL,
                        displayName TEXT NOT NULL,
                        kindCode TEXT NOT NULL,
                        phone TEXT NOT NULL,
                        alternatePhone TEXT NOT NULL,
                        email TEXT NOT NULL,
                        address TEXT NOT NULL,
                        nationalId TEXT NOT NULL,
                        companyRegistrationNumber TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        isArchived INTEGER NOT NULL,
                        PRIMARY KEY(partyId),
                        FOREIGN KEY(bookId) REFERENCES books(bookId)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_parties_bookId ON parties(bookId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_parties_bookId_displayName ON parties(bookId, displayName)")
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS party_roles (
                        partyId TEXT NOT NULL,
                        roleCode TEXT NOT NULL,
                        PRIMARY KEY(partyId, roleCode),
                        FOREIGN KEY(partyId) REFERENCES parties(partyId)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_party_roles_partyId ON party_roles(partyId)")
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS journal_entry_parties (
                        entryId TEXT NOT NULL,
                        partyId TEXT NOT NULL,
                        PRIMARY KEY(entryId),
                        FOREIGN KEY(entryId) REFERENCES journal_entries(entryId)
                            ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(partyId) REFERENCES parties(partyId)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_journal_entry_parties_partyId ON journal_entry_parties(partyId)")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE accounts ADD COLUMN parentAccountId TEXT REFERENCES accounts(accountId) ON UPDATE NO ACTION ON DELETE RESTRICT"
                )
                database.execSQL(
                    "ALTER TABLE accounts ADD COLUMN allowPosting INTEGER NOT NULL DEFAULT 1"
                )
                database.execSQL(
                    "ALTER TABLE accounts ADD COLUMN isCashAccount INTEGER NOT NULL DEFAULT 0"
                )
                // حساب‌های نقدی پیش‌فرض کاربران قدیمی باید پس از ارتقا همچنان قابل استفاده بمانند.
                database.execSQL(
                    "UPDATE accounts SET isCashAccount = 1 WHERE typeCode = 'ASSET' AND code IN ('1001', '1002', '1003')"
                )
                database.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_accounts_parentAccountId ON accounts(parentAccountId)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS obligations (
                        obligationId TEXT NOT NULL,
                        bookId TEXT NOT NULL,
                        partyId TEXT NOT NULL,
                        typeCode TEXT NOT NULL,
                        title TEXT NOT NULL,
                        description TEXT NOT NULL,
                        originalAmount INTEGER NOT NULL,
                        dueAt INTEGER,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL,
                        isArchived INTEGER NOT NULL,
                        PRIMARY KEY(obligationId),
                        FOREIGN KEY(bookId) REFERENCES books(bookId)
                            ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(partyId) REFERENCES parties(partyId)
                            ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_obligations_bookId ON obligations(bookId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_obligations_partyId ON obligations(partyId)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_obligations_bookId_typeCode ON obligations(bookId, typeCode)")
                database.execSQL("CREATE INDEX IF NOT EXISTS index_obligations_dueAt ON obligations(dueAt)")

                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS settlements (
                        settlementId TEXT NOT NULL,
                        obligationId TEXT NOT NULL,
                        journalEntryId TEXT NOT NULL,
                        amount INTEGER NOT NULL,
                        occurredAt INTEGER NOT NULL,
                        notes TEXT NOT NULL,
                        createdAt INTEGER NOT NULL,
                        PRIMARY KEY(settlementId),
                        FOREIGN KEY(obligationId) REFERENCES obligations(obligationId)
                            ON UPDATE NO ACTION ON DELETE RESTRICT,
                        FOREIGN KEY(journalEntryId) REFERENCES journal_entries(entryId)
                            ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                """.trimIndent())
                database.execSQL("CREATE INDEX IF NOT EXISTS index_settlements_obligationId ON settlements(obligationId)")
                database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_settlements_journalEntryId ON settlements(journalEntryId)")
            }
        }
    }
}

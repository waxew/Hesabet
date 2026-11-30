package com.waxew.hesabet.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [LocalProfileEntity::class, BookEntity::class],
    version = 1,
    exportSchema = true
)
abstract class HesabetDatabase : RoomDatabase() {
    abstract fun localProfileDao(): LocalProfileDao
    abstract fun bookDao(): BookDao
}

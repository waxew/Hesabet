package com.waxew.hesabet

import android.app.Application
import androidx.room.Room
import com.waxew.hesabet.data.local.HesabetDatabase
import com.waxew.hesabet.data.repository.BookRepository

class HesabetApplication : Application() {
    val database: HesabetDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            HesabetDatabase::class.java,
            "hesabet-local.db"
        ).build()
    }

    val bookRepository: BookRepository by lazy {
        BookRepository(database.localProfileDao(), database.bookDao())
    }
}

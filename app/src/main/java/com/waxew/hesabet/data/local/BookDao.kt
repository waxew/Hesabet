package com.waxew.hesabet.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("""
        SELECT * FROM books
        WHERE ownerProfileId = :ownerProfileId AND isArchived = 0
        ORDER BY updatedAt DESC
    """)
    fun observeActiveBooks(ownerProfileId: String): Flow<List<BookEntity>>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM books
            WHERE ownerProfileId = :ownerProfileId
              AND name = :name COLLATE NOCASE
              AND isArchived = 0
        )
    """)
    suspend fun existsActiveBook(ownerProfileId: String, name: String): Boolean

    @Insert
    suspend fun insert(book: BookEntity)

    @Query("""
        UPDATE books
        SET isArchived = 1, updatedAt = :updatedAt
        WHERE bookId = :bookId
    """)
    suspend fun archiveBook(bookId: String, updatedAt: Long)
}

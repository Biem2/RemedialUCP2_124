package com.example.remedialucp2_124.data.dao

import androidx.room.*
import com.example.remedialucp2_124.data.entity.BookCopy
import com.example.remedialucp2_124.data.entity.BookCopyStatus
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for BookCopy operations
 */
@Dao
interface BookCopyDao {
    
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(bookCopy: BookCopy): Long
    
    @Update
    suspend fun update(bookCopy: BookCopy)
    
    @Query("SELECT * FROM book_copies WHERE copyId = :copyId AND isDeleted = 0")
    suspend fun getCopyById(copyId: Long): BookCopy?
    
    @Query("SELECT * FROM book_copies WHERE bookId = :bookId AND isDeleted = 0 ORDER BY copyCode ASC")
    fun getCopiesForBook(bookId: Long): Flow<List<BookCopy>>
    
    @Query("SELECT * FROM book_copies WHERE copyCode = :copyCode AND isDeleted = 0")
    suspend fun getCopyByCode(copyCode: String): BookCopy?
    
    @Query("SELECT * FROM book_copies WHERE status = :status AND isDeleted = 0 ORDER BY copyCode ASC")
    fun getCopiesByStatus(status: BookCopyStatus): Flow<List<BookCopy>>
    
    @Query("""
        UPDATE book_copies 
        SET isDeleted = 1, deletedAt = :timestamp 
        WHERE copyId = :copyId
    """)
    suspend fun softDelete(copyId: Long, timestamp: Long = System.currentTimeMillis())
    
    @Query("""
        UPDATE book_copies 
        SET isDeleted = 1, deletedAt = :timestamp 
        WHERE bookId = :bookId AND isDeleted = 0
    """)
    suspend fun softDeleteByBook(bookId: Long, timestamp: Long = System.currentTimeMillis())
    
    @Query("SELECT COUNT(*) FROM book_copies WHERE bookId = :bookId AND status = 'AVAILABLE' AND isDeleted = 0")
    suspend fun getAvailableCopyCount(bookId: Long): Int
    
    @Query("SELECT COUNT(*) FROM book_copies WHERE bookId = :bookId AND isDeleted = 0")
    suspend fun getTotalCopyCount(bookId: Long): Int
}

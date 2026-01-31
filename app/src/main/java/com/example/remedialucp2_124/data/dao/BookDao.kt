package com.example.remedialucp2_124.data.dao

import androidx.room.*
import com.example.remedialucp2_124.data.entity.Book
import com.example.remedialucp2_124.data.entity.Author
import com.example.remedialucp2_124.data.entity.BookAuthor
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Book operations
 */
@Dao
interface BookDao {
    
    // ========== CREATE ==========
    
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(book: Book): Long
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBookAuthor(bookAuthor: BookAuthor)
    
    // ========== READ ==========
    
    @Query("SELECT * FROM books WHERE isDeleted = 0 ORDER BY title ASC")
    fun getAllBooks(): Flow<List<Book>>
    
    @Query("SELECT * FROM books WHERE bookId = :bookId AND isDeleted = 0")
    suspend fun getBookById(bookId: Long): Book?
    
    @Query("SELECT * FROM books WHERE bookId = :bookId AND isDeleted = 0")
    fun getBookByIdFlow(bookId: Long): Flow<Book?>
    
    @Query("SELECT * FROM books WHERE isbn = :isbn AND isDeleted = 0")
    suspend fun getBookByIsbn(isbn: String): Book?
    
    @Query("""
        SELECT * FROM books 
        WHERE categoryId = :categoryId AND isDeleted = 0 
        ORDER BY title ASC
    """)
    fun getBooksByCategory(categoryId: Long): Flow<List<Book>>
    
    @Query("""
        SELECT * FROM books 
        WHERE (title LIKE '%' || :query || '%' OR isbn LIKE '%' || :query || '%') 
        AND isDeleted = 0 
        ORDER BY title ASC
    """)
    fun searchBooks(query: String): Flow<List<Book>>
    
    // Get books with authors (many-to-many)
    @Query("""
        SELECT a.* FROM authors a
        INNER JOIN book_authors ba ON a.authorId = ba.authorId
        WHERE ba.bookId = :bookId AND a.isDeleted = 0
        ORDER BY ba.authorOrder ASC
    """)
    fun getAuthorsForBook(bookId: Long): Flow<List<Author>>
    
    @Query("""
        SELECT b.* FROM books b
        INNER JOIN book_authors ba ON b.bookId = ba.bookId
        WHERE ba.authorId = :authorId AND b.isDeleted = 0
        ORDER BY b.title ASC
    """)
    fun getBooksForAuthor(authorId: Long): Flow<List<Book>>
    
    // ========== UPDATE ==========
    
    @Update
    suspend fun update(book: Book)
    
    @Query("""
        UPDATE books 
        SET categoryId = NULL, updatedAt = :timestamp 
        WHERE categoryId = :categoryId AND isDeleted = 0
    """)
    suspend fun moveBooksToUncategorized(categoryId: Long, timestamp: Long = System.currentTimeMillis())
    
    // ========== DELETE ==========
    
    @Query("""
        UPDATE books 
        SET isDeleted = 1, deletedAt = :timestamp 
        WHERE bookId = :bookId
    """)
    suspend fun softDelete(bookId: Long, timestamp: Long = System.currentTimeMillis())
    
    @Query("""
        UPDATE books 
        SET isDeleted = 1, deletedAt = :timestamp 
        WHERE categoryId = :categoryId AND isDeleted = 0
    """)
    suspend fun softDeleteByCategory(categoryId: Long, timestamp: Long = System.currentTimeMillis())
    
    @Delete
    suspend fun hardDelete(book: Book)
    
    @Query("DELETE FROM book_authors WHERE bookId = :bookId")
    suspend fun deleteBookAuthors(bookId: Long)
    
    // ========== UTILITY ==========
    
    @Query("SELECT COUNT(*) FROM books WHERE categoryId = :categoryId AND isDeleted = 0")
    suspend fun getBookCountByCategory(categoryId: Long): Int
}

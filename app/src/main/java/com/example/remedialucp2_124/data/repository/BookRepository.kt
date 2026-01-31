package com.example.remedialucp2_124.data.repository

import com.example.remedialucp2_124.data.dao.BookDao
import com.example.remedialucp2_124.data.dao.BookCopyDao
import com.example.remedialucp2_124.data.entity.Book
import com.example.remedialucp2_124.data.entity.BookCopy
import com.example.remedialucp2_124.data.entity.BookAuthor
import com.example.remedialucp2_124.data.entity.Author
import com.example.remedialucp2_124.utils.AuditLogger
import com.example.remedialucp2_124.utils.ValidationUtils
import com.example.remedialucp2_124.utils.ValidationResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import androidx.room.withTransaction
import com.example.remedialucp2_124.data.LibraryDatabase

/**
 * Repository for Book operations with validation and audit logging
 */
@Singleton
class BookRepository @Inject constructor(
    private val bookDao: BookDao,
    private val bookCopyDao: BookCopyDao,
    private val auditLogger: AuditLogger,
    private val database: LibraryDatabase
) {
    
    // ========== READ OPERATIONS ==========
    
    fun getAllBooks(): Flow<List<Book>> = bookDao.getAllBooks()
    
    suspend fun getBookById(bookId: Long): Book? = bookDao.getBookById(bookId)
    
    fun getBookByIdFlow(bookId: Long): Flow<Book?> = bookDao.getBookByIdFlow(bookId)
    
    fun getBooksByCategory(categoryId: Long): Flow<List<Book>> = bookDao.getBooksByCategory(categoryId)
    
    fun searchBooks(query: String): Flow<List<Book>> = bookDao.searchBooks(query)
    
    fun getAuthorsForBook(bookId: Long): Flow<List<Author>> = bookDao.getAuthorsForBook(bookId)
    
    fun getBooksForAuthor(authorId: Long): Flow<List<Book>> = bookDao.getBooksForAuthor(authorId)
    
    fun getCopiesForBook(bookId: Long): Flow<List<BookCopy>> = bookCopyDao.getCopiesForBook(bookId)
    
    suspend fun getAvailableCopyCount(bookId: Long): Int = bookCopyDao.getAvailableCopyCount(bookId)
    
    suspend fun getTotalCopyCount(bookId: Long): Int = bookCopyDao.getTotalCopyCount(bookId)
    
    // ========== CREATE OPERATIONS ==========
    
    suspend fun insertBook(book: Book, authorIds: List<Long> = emptyList()): Result<Long> {
        // Validate all fields
        val titleValidation = ValidationUtils.validateTitle(book.title)
        if (titleValidation is ValidationResult.Error) {
            return Result.failure(Exception(titleValidation.message))
        }
        
        val isbnValidation = ValidationUtils.validateIsbn(book.isbn)
        if (isbnValidation is ValidationResult.Error) {
            return Result.failure(Exception(isbnValidation.message))
        }
        
        val publisherValidation = ValidationUtils.validatePublisher(book.publisher)
        if (publisherValidation is ValidationResult.Error) {
            return Result.failure(Exception(publisherValidation.message))
        }
        
        val yearValidation = ValidationUtils.validatePublicationYear(book.publicationYear)
        if (yearValidation is ValidationResult.Error) {
            return Result.failure(Exception(yearValidation.message))
        }
        
        val descValidation = ValidationUtils.validateDescription(book.description)
        if (descValidation is ValidationResult.Error) {
            return Result.failure(Exception(descValidation.message))
        }
        
        // Check for duplicate ISBN
        val existingBook = bookDao.getBookByIsbn(book.isbn)
        if (existingBook != null) {
            return Result.failure(Exception("Buku dengan ISBN ${book.isbn} sudah ada"))
        }
        
        return try {
            val bookId = database.withTransaction {
                val id = bookDao.insert(book)
                
                // Insert book-author relationships
                authorIds.forEachIndexed { index, authorId ->
                    bookDao.insertBookAuthor(BookAuthor(id, authorId, index))
                }
                
                auditLogger.logInsert("books", id, book)
                id
            }
            Result.success(bookId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun insertBookCopy(bookCopy: BookCopy): Result<Long> {
        // Validate copy code
        val codeValidation = ValidationUtils.validateCopyCode(bookCopy.copyCode)
        if (codeValidation is ValidationResult.Error) {
            return Result.failure(Exception(codeValidation.message))
        }
        
        // Check for duplicate copy code
        val existingCopy = bookCopyDao.getCopyByCode(bookCopy.copyCode)
        if (existingCopy != null) {
            return Result.failure(Exception("Kode buku ${bookCopy.copyCode} sudah digunakan"))
        }
        
        return try {
            val copyId = bookCopyDao.insert(bookCopy)
            auditLogger.logInsert("book_copies", copyId, bookCopy)
            Result.success(copyId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== UPDATE OPERATIONS ==========
    
    suspend fun updateBook(book: Book): Result<Unit> {
        // Validate all fields
        val titleValidation = ValidationUtils.validateTitle(book.title)
        if (titleValidation is ValidationResult.Error) {
            return Result.failure(Exception(titleValidation.message))
        }
        
        val publisherValidation = ValidationUtils.validatePublisher(book.publisher)
        if (publisherValidation is ValidationResult.Error) {
            return Result.failure(Exception(publisherValidation.message))
        }
        
        val yearValidation = ValidationUtils.validatePublicationYear(book.publicationYear)
        if (yearValidation is ValidationResult.Error) {
            return Result.failure(Exception(yearValidation.message))
        }
        
        return try {
            val oldBook = bookDao.getBookById(book.bookId)
            if (oldBook != null) {
                auditLogger.logUpdate("books", book.bookId, oldBook, book)
            }
            bookDao.update(book.copy(updatedAt = System.currentTimeMillis()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateBookCopy(bookCopy: BookCopy): Result<Unit> {
        return try {
            val oldCopy = bookCopyDao.getCopyById(bookCopy.copyId)
            if (oldCopy != null) {
                auditLogger.logUpdate("book_copies", bookCopy.copyId, oldCopy, bookCopy)
            }
            bookCopyDao.update(bookCopy.copy(updatedAt = System.currentTimeMillis()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateBookAuthors(bookId: Long, authorIds: List<Long>): Result<Unit> {
        return try {
            database.withTransaction {
                // Remove existing relationships
                bookDao.deleteBookAuthors(bookId)
                
                // Insert new relationships
                authorIds.forEachIndexed { index, authorId ->
                    bookDao.insertBookAuthor(BookAuthor(bookId, authorId, index))
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== DELETE OPERATIONS ==========
    
    suspend fun softDeleteBook(bookId: Long): Result<Unit> {
        return try {
            val book = bookDao.getBookById(bookId)
            if (book != null) {
                auditLogger.logDelete("books", bookId, book)
            }
            bookDao.softDelete(bookId)
            // Also soft delete all copies
            bookCopyDao.softDeleteByBook(bookId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun softDeleteBookCopy(copyId: Long): Result<Unit> {
        return try {
            val copy = bookCopyDao.getCopyById(copyId)
            if (copy != null) {
                auditLogger.logDelete("book_copies", copyId, copy)
            }
            bookCopyDao.softDelete(copyId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

package com.example.remedialucp2_124.data.repository

import com.example.remedialucp2_124.data.dao.AuthorDao
import com.example.remedialucp2_124.data.entity.Author
import com.example.remedialucp2_124.utils.AuditLogger
import com.example.remedialucp2_124.utils.ValidationUtils
import com.example.remedialucp2_124.utils.ValidationResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for Author operations
 */
@Singleton
class AuthorRepository @Inject constructor(
    private val authorDao: AuthorDao,
    private val auditLogger: AuditLogger
) {
    
    fun getAllAuthors(): Flow<List<Author>> = authorDao.getAllAuthors()
    
    suspend fun getAuthorById(authorId: Long): Author? = authorDao.getAuthorById(authorId)
    
    fun searchAuthors(query: String): Flow<List<Author>> = authorDao.searchAuthors(query)
    
    suspend fun insertAuthor(author: Author): Result<Long> {
        // Validate author name
        val nameValidation = ValidationUtils.validateAuthorName(author.name)
        if (nameValidation is ValidationResult.Error) {
            return Result.failure(Exception(nameValidation.message))
        }
        
        // Validate biography
        val bioValidation = ValidationUtils.validateDescription(author.biography, 5000)
        if (bioValidation is ValidationResult.Error) {
            return Result.failure(Exception(bioValidation.message))
        }
        
        return try {
            val authorId = authorDao.insert(author)
            auditLogger.logInsert("authors", authorId, author)
            Result.success(authorId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun updateAuthor(author: Author): Result<Unit> {
        val nameValidation = ValidationUtils.validateAuthorName(author.name)
        if (nameValidation is ValidationResult.Error) {
            return Result.failure(Exception(nameValidation.message))
        }
        
        return try {
            val oldAuthor = authorDao.getAuthorById(author.authorId)
            if (oldAuthor != null) {
                auditLogger.logUpdate("authors", author.authorId, oldAuthor, author)
            }
            authorDao.update(author.copy(updatedAt = System.currentTimeMillis()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun softDeleteAuthor(authorId: Long): Result<Unit> {
        return try {
            val author = authorDao.getAuthorById(authorId)
            if (author != null) {
                auditLogger.logDelete("authors", authorId, author)
            }
            authorDao.softDelete(authorId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getAuthorCount(): Int = authorDao.getAuthorCount()
}

package com.example.remedialucp2_124.data.repository

import com.example.remedialucp2_124.data.dao.CategoryDao
import com.example.remedialucp2_124.data.dao.BookDao
import com.example.remedialucp2_124.data.dao.BookCopyDao
import com.example.remedialucp2_124.data.entity.Category
import com.example.remedialucp2_124.data.entity.BookCopyStatus
import com.example.remedialucp2_124.utils.AuditLogger
import com.example.remedialucp2_124.utils.ValidationUtils
import com.example.remedialucp2_124.utils.ValidationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton
import androidx.room.withTransaction
import com.example.remedialucp2_124.data.LibraryDatabase

/**
 * Result type for category deletion operations
 */
sealed class CategoryDeletionResult {
    object Success : CategoryDeletionResult()
    data class HasBorrowedBooks(val borrowedCount: Int) : CategoryDeletionResult()
    data class Error(val message: String) : CategoryDeletionResult()
}

/**
 * Options for handling books when deleting a category
 */
enum class CategoryDeletionOption {
    SOFT_DELETE_BOOKS,      // Soft delete all books in the category
    MOVE_TO_UNCATEGORIZED   // Move books to "Uncategorized" status
}

/**
 * Repository for Category operations with hierarchical support
 */
@Singleton
class CategoryRepository @Inject constructor(
    private val categoryDao: CategoryDao,
    private val bookDao: BookDao,
    private val bookCopyDao: BookCopyDao,
    private val auditLogger: AuditLogger,
    private val database: LibraryDatabase
) {
    
    // ========== READ OPERATIONS ==========
    
    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories()
    
    fun getRootCategories(): Flow<List<Category>> = categoryDao.getRootCategories()
    
    fun getSubCategories(parentId: Long): Flow<List<Category>> = categoryDao.getSubCategories(parentId)
    
    suspend fun getCategoryById(categoryId: Long): Category? = categoryDao.getCategoryById(categoryId)
    
    fun searchCategories(query: String): Flow<List<Category>> = categoryDao.searchCategories(query)
    
    /**
     * Get all books in a category including all sub-categories recursively
     */
    suspend fun getBooksInCategoryRecursive(categoryId: Long) = database.withTransaction {
        val allCategoryIds = categoryDao.getAllDescendantCategoryIds(categoryId)
        // Return all category IDs for use in book queries
        allCategoryIds
    }
    
    // ========== CREATE OPERATIONS ==========
    
    suspend fun insertCategory(category: Category): Result<Long> {
        // Validate category name
        val nameValidation = ValidationUtils.validateCategoryName(category.name)
        if (nameValidation is ValidationResult.Error) {
            return Result.failure(Exception(nameValidation.message))
        }
        
        // Validate description
        val descValidation = ValidationUtils.validateDescription(category.description)
        if (descValidation is ValidationResult.Error) {
            return Result.failure(Exception(descValidation.message))
        }
        
        // Check for cyclic reference if parent is set
        if (category.parentCategoryId != null) {
            val hasCycle = detectCyclicReference(category.categoryId, category.parentCategoryId)
            if (hasCycle) {
                return Result.failure(Exception("Cyclic reference detected: Cannot set parent category"))
            }
        }
        
        return try {
            val categoryId = categoryDao.insert(category)
            auditLogger.logInsert("categories", categoryId, category)
            Result.success(categoryId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== UPDATE OPERATIONS ==========
    
    suspend fun updateCategory(category: Category): Result<Unit> {
        // Validate category name
        val nameValidation = ValidationUtils.validateCategoryName(category.name)
        if (nameValidation is ValidationResult.Error) {
            return Result.failure(Exception(nameValidation.message))
        }
        
        // Check for cyclic reference if parent is set
        if (category.parentCategoryId != null) {
            val hasCycle = detectCyclicReference(category.categoryId, category.parentCategoryId)
            if (hasCycle) {
                return Result.failure(Exception("Cyclic reference detected: Cannot set this parent category"))
            }
        }
        
        return try {
            val oldCategory = categoryDao.getCategoryById(category.categoryId)
            if (oldCategory != null) {
                auditLogger.logUpdate("categories", category.categoryId, oldCategory, category)
            }
            categoryDao.update(category.copy(updatedAt = System.currentTimeMillis()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // ========== DELETE OPERATIONS ==========
    
    /**
     * Check if category can be deleted (no borrowed books)
     * Returns the number of borrowed books if any exist
     */
    suspend fun checkCategoryDeletionEligibility(categoryId: Long): CategoryDeletionResult {
        return try {
            database.withTransaction {
                // Get all descendant category IDs (including this category)
                val allCategoryIds = categoryDao.getAllDescendantCategoryIds(categoryId)
                
                // Check if any books in these categories have borrowed copies
                var borrowedCount = 0
                for (catId in allCategoryIds) {
                    val books = bookDao.getBooksByCategory(catId).first()
                    for (book in books) {
                        val copies = bookCopyDao.getCopiesForBook(book.bookId).first()
                        val hasBorrowed = copies.any { it.status == BookCopyStatus.BORROWED }
                        if (hasBorrowed) {
                            borrowedCount++
                        }
                    }
                }
                
                if (borrowedCount > 0) {
                    CategoryDeletionResult.HasBorrowedBooks(borrowedCount)
                } else {
                    CategoryDeletionResult.Success
                }
            }
        } catch (e: Exception) {
            CategoryDeletionResult.Error(e.message ?: "Unknown error")
        }
    }
    
    /**
     * Delete category with transaction rollback if borrowed books exist
     * If no borrowed books, apply the specified deletion option
     */
    suspend fun deleteCategory(
        categoryId: Long,
        option: CategoryDeletionOption
    ): CategoryDeletionResult {
        return try {
            database.withTransaction {
                // First check eligibility
                val eligibility = checkCategoryDeletionEligibility(categoryId)
                
                if (eligibility is CategoryDeletionResult.HasBorrowedBooks) {
                    // Rollback will happen automatically by throwing exception
                    throw Exception("Cannot delete category: ${eligibility.borrowedCount} books are currently borrowed")
                }
                
                // Get all descendant categories
                val allCategoryIds = categoryDao.getAllDescendantCategoryIds(categoryId)
                
                // Handle books based on option
                when (option) {
                    CategoryDeletionOption.SOFT_DELETE_BOOKS -> {
                        // Soft delete all books in all categories
                        for (catId in allCategoryIds) {
                            val category = categoryDao.getCategoryById(catId)
                            if (category != null) {
                                auditLogger.logDelete("categories", catId, category)
                            }
                            bookDao.softDeleteByCategory(catId)
                        }
                    }
                    CategoryDeletionOption.MOVE_TO_UNCATEGORIZED -> {
                        // Move all books to uncategorized (categoryId = null)
                        for (catId in allCategoryIds) {
                            bookDao.moveBooksToUncategorized(catId)
                        }
                    }
                }
                
                // Soft delete all categories
                val timestamp = System.currentTimeMillis()
                categoryDao.softDeleteMultiple(allCategoryIds, timestamp)
                
                CategoryDeletionResult.Success
            }
        } catch (e: Exception) {
            // Transaction automatically rolled back
            if (e.message?.contains("borrowed") == true) {
                // Extract borrowed count from message if possible
                CategoryDeletionResult.HasBorrowedBooks(0)
            } else {
                CategoryDeletionResult.Error(e.message ?: "Failed to delete category")
            }
        }
    }
    
    // ========== CYCLIC REFERENCE DETECTION ==========
    
    /**
     * Detect if setting newParentId as parent of categoryId would create a cycle
     * Returns true if cycle detected, false otherwise
     */
    private suspend fun detectCyclicReference(categoryId: Long, newParentId: Long): Boolean {
        if (categoryId == 0L) {
            // New category, no cycle possible
            return false
        }
        
        if (categoryId == newParentId) {
            // Category cannot be its own parent
            return true
        }
        
        // Get all ancestors of the new parent
        val ancestorIds = categoryDao.getAllAncestorCategoryIds(newParentId)
        
        // If categoryId is in the ancestor chain, it would create a cycle
        return ancestorIds.contains(categoryId)
    }
    
    // ========== UTILITY ==========
    
    suspend fun getSubCategoryCount(parentId: Long): Int = categoryDao.getSubCategoryCount(parentId)
    
    suspend fun getTotalCategoryCount(): Int = categoryDao.getTotalCategoryCount()
}

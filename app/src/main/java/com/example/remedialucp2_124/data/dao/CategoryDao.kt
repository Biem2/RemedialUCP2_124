package com.example.remedialucp2_124.data.dao

import androidx.room.*
import com.example.remedialucp2_124.data.entity.Category
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Category operations with hierarchical support
 */
@Dao
interface CategoryDao {
    
    // ========== CREATE ==========
    
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(category: Category): Long
    
    // ========== READ ==========
    
    @Query("SELECT * FROM categories WHERE categoryId = :categoryId AND isDeleted = 0")
    suspend fun getCategoryById(categoryId: Long): Category?
    
    @Query("SELECT * FROM categories WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAllCategories(): Flow<List<Category>>
    
    @Query("SELECT * FROM categories WHERE parentCategoryId IS NULL AND isDeleted = 0 ORDER BY name ASC")
    fun getRootCategories(): Flow<List<Category>>
    
    @Query("SELECT * FROM categories WHERE parentCategoryId = :parentId AND isDeleted = 0 ORDER BY name ASC")
    fun getSubCategories(parentId: Long): Flow<List<Category>>
    
    @Query("SELECT * FROM categories WHERE parentCategoryId = :parentId AND isDeleted = 0 ORDER BY name ASC")
    suspend fun getSubCategoriesSync(parentId: Long): List<Category>
    
    /**
     * Get all descendant category IDs recursively.
     * This is used for recursive book queries.
     */
    @Query("""
        WITH RECURSIVE category_tree AS (
            SELECT categoryId FROM categories WHERE categoryId = :categoryId AND isDeleted = 0
            UNION ALL
            SELECT c.categoryId FROM categories c
            INNER JOIN category_tree ct ON c.parentCategoryId = ct.categoryId
            WHERE c.isDeleted = 0
        )
        SELECT categoryId FROM category_tree
    """)
    suspend fun getAllDescendantCategoryIds(categoryId: Long): List<Long>
    
    /**
     * Get all ancestor category IDs recursively.
     * This is used for cyclic reference detection.
     */
    @Query("""
        WITH RECURSIVE category_ancestors AS (
            SELECT categoryId, parentCategoryId FROM categories WHERE categoryId = :categoryId AND isDeleted = 0
            UNION ALL
            SELECT c.categoryId, c.parentCategoryId FROM categories c
            INNER JOIN category_ancestors ca ON c.categoryId = ca.parentCategoryId
            WHERE c.isDeleted = 0
        )
        SELECT categoryId FROM category_ancestors
    """)
    suspend fun getAllAncestorCategoryIds(categoryId: Long): List<Long>
    
    @Query("SELECT * FROM categories WHERE name LIKE '%' || :query || '%' AND isDeleted = 0 ORDER BY name ASC")
    fun searchCategories(query: String): Flow<List<Category>>
    
    // ========== UPDATE ==========
    
    @Update
    suspend fun update(category: Category)
    
    // ========== DELETE ==========
    
    @Query("""
        UPDATE categories 
        SET isDeleted = 1, deletedAt = :timestamp 
        WHERE categoryId = :categoryId
    """)
    suspend fun softDelete(categoryId: Long, timestamp: Long = System.currentTimeMillis())
    
    @Query("""
        UPDATE categories 
        SET isDeleted = 1, deletedAt = :timestamp 
        WHERE categoryId IN (:categoryIds)
    """)
    suspend fun softDeleteMultiple(categoryIds: List<Long>, timestamp: Long = System.currentTimeMillis())
    
    @Delete
    suspend fun hardDelete(category: Category)
    
    // ========== UTILITY ==========
    
    @Query("SELECT COUNT(*) FROM categories WHERE parentCategoryId = :parentId AND isDeleted = 0")
    suspend fun getSubCategoryCount(parentId: Long): Int
    
    @Query("SELECT COUNT(*) FROM categories WHERE isDeleted = 0")
    suspend fun getTotalCategoryCount(): Int
}

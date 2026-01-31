package com.example.remedialucp2_124.data.dao

import androidx.room.*
import com.example.remedialucp2_124.data.entity.Author
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Author operations
 */
@Dao
interface AuthorDao {
    
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(author: Author): Long
    
    @Update
    suspend fun update(author: Author)
    
    @Query("SELECT * FROM authors WHERE authorId = :authorId AND isDeleted = 0")
    suspend fun getAuthorById(authorId: Long): Author?
    
    @Query("SELECT * FROM authors WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAllAuthors(): Flow<List<Author>>
    
    @Query("SELECT * FROM authors WHERE name LIKE '%' || :query || '%' AND isDeleted = 0 ORDER BY name ASC")
    fun searchAuthors(query: String): Flow<List<Author>>
    
    @Query("""
        UPDATE authors 
        SET isDeleted = 1, deletedAt = :timestamp 
        WHERE authorId = :authorId
    """)
    suspend fun softDelete(authorId: Long, timestamp: Long = System.currentTimeMillis())
    
    @Delete
    suspend fun hardDelete(author: Author)
    
    @Query("SELECT COUNT(*) FROM authors WHERE isDeleted = 0")
    suspend fun getAuthorCount(): Int
}

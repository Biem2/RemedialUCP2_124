package com.example.remedialucp2_124.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

/**
 * Entity representing a book title with metadata.
 * One book can have multiple physical copies (BookCopy entities).
 */
@Entity(
    tableName = "books",
    indices = [
        Index(value = ["isbn"], unique = true),
        Index(value = ["categoryId"]),
        Index(value = ["isDeleted"])
    ]
)
data class Book(
    @PrimaryKey(autoGenerate = true)
    val bookId: Long = 0,
    
    val title: String,
    val isbn: String,
    val publisher: String,
    val publicationYear: Int,
    val description: String = "",
    val categoryId: Long? = null, // Nullable for "Uncategorized" books
    
    // Soft delete fields
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null, // Timestamp in milliseconds
    
    // Audit fields
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

package com.example.remedialucp2_124.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

/**
 * Entity representing a book author.
 */
@Entity(
    tableName = "authors",
    indices = [
        Index(value = ["name"]),
        Index(value = ["isDeleted"])
    ]
)
data class Author(
    @PrimaryKey(autoGenerate = true)
    val authorId: Long = 0,
    
    val name: String,
    val biography: String = "",
    val birthYear: Int? = null,
    
    // Soft delete fields
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    
    // Audit fields
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

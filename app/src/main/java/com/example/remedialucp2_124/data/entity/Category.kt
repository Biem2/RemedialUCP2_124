package com.example.remedialucp2_124.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Entity representing hierarchical book categories.
 * Self-referencing structure allows unlimited depth of sub-categories.
 */
@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = Category::class,
            parentColumns = ["categoryId"],
            childColumns = ["parentCategoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["parentCategoryId"]),
        Index(value = ["name"]),
        Index(value = ["isDeleted"])
    ]
)
data class Category(
    @PrimaryKey(autoGenerate = true)
    val categoryId: Long = 0,
    
    val name: String,
    val description: String = "",
    val parentCategoryId: Long? = null, // Null for root categories
    
    // Soft delete fields
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    
    // Audit fields
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

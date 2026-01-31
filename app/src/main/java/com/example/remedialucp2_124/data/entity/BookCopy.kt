package com.example.remedialucp2_124.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Status of a physical book copy
 */
enum class BookCopyStatus {
    AVAILABLE,
    BORROWED,
    MAINTENANCE
}

/**
 * Entity representing a physical book instance.
 * Each copy has a unique ID and tracks its availability status.
 */
@Entity(
    tableName = "book_copies",
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["bookId"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["bookId"]),
        Index(value = ["copyCode"], unique = true),
        Index(value = ["status"]),
        Index(value = ["isDeleted"])
    ]
)
data class BookCopy(
    @PrimaryKey(autoGenerate = true)
    val copyId: Long = 0,
    
    val bookId: Long,
    val copyCode: String, // Unique identifier for this physical copy (e.g., "BK-001-001")
    val status: BookCopyStatus = BookCopyStatus.AVAILABLE,
    val condition: String = "Good", // Physical condition
    val location: String = "", // Shelf location
    
    // Soft delete fields
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null,
    
    // Audit fields
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

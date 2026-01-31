package com.example.remedialucp2_124.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Junction table for many-to-many relationship between Books and Authors.
 * One book can have multiple authors, and one author can write multiple books.
 */
@Entity(
    tableName = "book_authors",
    primaryKeys = ["bookId", "authorId"],
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = ["bookId"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Author::class,
            parentColumns = ["authorId"],
            childColumns = ["authorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["bookId"]),
        Index(value = ["authorId"])
    ]
)
data class BookAuthor(
    val bookId: Long,
    val authorId: Long,
    val authorOrder: Int = 0 // Order of author in book (for multiple authors)
)

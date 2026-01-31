package com.example.remedialucp2_124.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.remedialucp2_124.data.entity.*
import com.example.remedialucp2_124.data.dao.*

/**
 * Type converters for Room database
 */
class Converters {
    @androidx.room.TypeConverter
    fun fromBookCopyStatus(status: BookCopyStatus): String {
        return status.name
    }
    
    @androidx.room.TypeConverter
    fun toBookCopyStatus(value: String): BookCopyStatus {
        return BookCopyStatus.valueOf(value)
    }
    
    @androidx.room.TypeConverter
    fun fromAuditOperation(operation: AuditOperation): String {
        return operation.name
    }
    
    @androidx.room.TypeConverter
    fun toAuditOperation(value: String): AuditOperation {
        return AuditOperation.valueOf(value)
    }
}

/**
 * Main Room database for the Library Management System
 */
@Database(
    entities = [
        Book::class,
        BookCopy::class,
        Author::class,
        BookAuthor::class,
        Category::class,
        AuditLog::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class LibraryDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun bookCopyDao(): BookCopyDao
    abstract fun authorDao(): AuthorDao
    abstract fun categoryDao(): CategoryDao
    abstract fun auditLogDao(): AuditLogDao
}

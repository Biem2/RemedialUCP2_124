package com.example.remedialucp2_124.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

/**
 * Type of database operation for audit logging
 */
enum class AuditOperation {
    INSERT,
    UPDATE,
    DELETE
}

/**
 * Entity for tracking all database changes.
 * Stores before and after snapshots of data in JSON format.
 */
@Entity(
    tableName = "audit_logs",
    indices = [
        Index(value = ["tableName"]),
        Index(value = ["recordId"]),
        Index(value = ["operation"]),
        Index(value = ["timestamp"])
    ]
)
data class AuditLog(
    @PrimaryKey(autoGenerate = true)
    val auditId: Long = 0,
    
    val tableName: String,
    val recordId: Long,
    val operation: AuditOperation,
    val beforeData: String? = null, // JSON snapshot before change
    val afterData: String? = null,  // JSON snapshot after change
    val userId: String = "system", // User who made the change
    val timestamp: Long = System.currentTimeMillis()
)

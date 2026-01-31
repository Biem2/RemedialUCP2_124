package com.example.remedialucp2_124.utils

import com.example.remedialucp2_124.data.dao.AuditLogDao
import com.example.remedialucp2_124.data.entity.AuditLog
import com.example.remedialucp2_124.data.entity.AuditOperation
import com.google.gson.Gson
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for creating audit log entries
 */
@Singleton
class AuditLogger @Inject constructor(
    private val auditLogDao: AuditLogDao,
    private val gson: Gson
) {
    
    /**
     * Log an INSERT operation
     */
    suspend fun logInsert(
        tableName: String,
        recordId: Long,
        afterData: Any,
        userId: String = "system"
    ) {
        val auditLog = AuditLog(
            tableName = tableName,
            recordId = recordId,
            operation = AuditOperation.INSERT,
            beforeData = null,
            afterData = gson.toJson(afterData),
            userId = userId,
            timestamp = System.currentTimeMillis()
        )
        auditLogDao.insert(auditLog)
    }
    
    /**
     * Log an UPDATE operation
     */
    suspend fun logUpdate(
        tableName: String,
        recordId: Long,
        beforeData: Any,
        afterData: Any,
        userId: String = "system"
    ) {
        val auditLog = AuditLog(
            tableName = tableName,
            recordId = recordId,
            operation = AuditOperation.UPDATE,
            beforeData = gson.toJson(beforeData),
            afterData = gson.toJson(afterData),
            userId = userId,
            timestamp = System.currentTimeMillis()
        )
        auditLogDao.insert(auditLog)
    }
    
    /**
     * Log a DELETE operation
     */
    suspend fun logDelete(
        tableName: String,
        recordId: Long,
        beforeData: Any,
        userId: String = "system"
    ) {
        val auditLog = AuditLog(
            tableName = tableName,
            recordId = recordId,
            operation = AuditOperation.DELETE,
            beforeData = gson.toJson(beforeData),
            afterData = null,
            userId = userId,
            timestamp = System.currentTimeMillis()
        )
        auditLogDao.insert(auditLog)
    }
}

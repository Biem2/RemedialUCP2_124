package com.example.remedialucp2_124.data.dao

import androidx.room.*
import com.example.remedialucp2_124.data.entity.AuditLog
import com.example.remedialucp2_124.data.entity.AuditOperation
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for AuditLog operations
 */
@Dao
interface AuditLogDao {
    
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(auditLog: AuditLog): Long
    
    @Query("SELECT * FROM audit_logs WHERE auditId = :auditId")
    suspend fun getAuditLogById(auditId: Long): AuditLog?
    
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentAuditLogs(limit: Int = 100): Flow<List<AuditLog>>
    
    @Query("""
        SELECT * FROM audit_logs 
        WHERE tableName = :tableName AND recordId = :recordId 
        ORDER BY timestamp DESC
    """)
    fun getAuditLogsForRecord(tableName: String, recordId: Long): Flow<List<AuditLog>>
    
    @Query("""
        SELECT * FROM audit_logs 
        WHERE tableName = :tableName 
        ORDER BY timestamp DESC
    """)
    fun getAuditLogsForTable(tableName: String): Flow<List<AuditLog>>
    
    @Query("""
        SELECT * FROM audit_logs 
        WHERE operation = :operation 
        ORDER BY timestamp DESC
    """)
    fun getAuditLogsByOperation(operation: AuditOperation): Flow<List<AuditLog>>
    
    @Query("""
        SELECT * FROM audit_logs 
        WHERE timestamp BETWEEN :startTime AND :endTime 
        ORDER BY timestamp DESC
    """)
    fun getAuditLogsByTimeRange(startTime: Long, endTime: Long): Flow<List<AuditLog>>
    
    @Query("DELETE FROM audit_logs WHERE timestamp < :beforeTimestamp")
    suspend fun deleteOldAuditLogs(beforeTimestamp: Long)
}

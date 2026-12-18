package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AppBlockedCount
import kotlinx.coroutines.flow.Flow

@Dao
interface ShieldDao {
    @Query("SELECT * FROM app_rules ORDER BY isEnabled DESC, isSocialPreset DESC, appName COLLATE NOCASE ASC")
    fun observeAllRules(): Flow<List<AppRuleEntity>>

    @Query("SELECT * FROM app_rules WHERE packageName = :packageName LIMIT 1")
    suspend fun getRule(packageName: String): AppRuleEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRulesIfMissing(rules: List<AppRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRule(rule: AppRuleEntity)

    @Query("DELETE FROM app_rules WHERE packageName = :packageName")
    suspend fun deleteRuleByPackage(packageName: String)

    @Query("DELETE FROM app_rules")
    suspend fun clearAllRules()

    @Insert
    suspend fun insertBlockEvent(event: BlockEventEntity)

    @Query("SELECT COUNT(*) FROM block_events WHERE dateKey = :dateKey AND actionType = 'BLOCKED'")
    fun observeTodayBlockedCount(dateKey: String): Flow<Int>

    @Query("SELECT * FROM block_events WHERE timestampMs >= :sinceMs ORDER BY timestampMs DESC")
    fun observeEventsSince(sinceMs: Long): Flow<List<BlockEventEntity>>

    @Query(
        """
        SELECT packageName, appName, COUNT(*) as count
        FROM block_events
        WHERE timestampMs >= :sinceMs AND actionType = 'BLOCKED'
        GROUP BY packageName, appName
        ORDER BY count DESC
        LIMIT 8
        """
    )
    fun observeTopBlockedApps(sinceMs: Long): Flow<List<AppBlockedCount>>

    // Focus Tasks
    @Query(
        """
        SELECT * FROM focus_tasks
        ORDER BY isCompleted ASC,
                 CASE WHEN priorityName = 'URGENT' THEN 0 ELSE 1 END ASC,
                 createdAtMs DESC
        """
    )
    fun observeAllTasks(): Flow<List<FocusTaskEntity>>

    @Query(
        """
        SELECT * FROM focus_tasks
        WHERE isCompleted = 0
        ORDER BY CASE WHEN priorityName = 'URGENT' THEN 0 ELSE 1 END ASC,
                 createdAtMs ASC
        LIMIT 1
        """
    )
    suspend fun getTopPendingTask(): FocusTaskEntity?

    @Insert
    suspend fun insertTask(task: FocusTaskEntity): Long

    @Update
    suspend fun updateTask(task: FocusTaskEntity)

    @Query("DELETE FROM focus_tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query("DELETE FROM focus_tasks WHERE isCompleted = 1")
    suspend fun clearCompletedTasks()

    // Focus Sessions
    @Insert
    suspend fun insertFocusSession(session: FocusSessionEntity)

    @Query("SELECT COALESCE(SUM(durationMinutes), 0) FROM focus_sessions WHERE dateKey = :dateKey")
    fun observeTodayFocusMinutes(dateKey: String): Flow<Int>
}

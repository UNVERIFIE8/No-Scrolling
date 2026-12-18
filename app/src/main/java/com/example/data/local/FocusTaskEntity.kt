package com.example.data.local

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.TaskPriority

@Immutable
@Entity(tableName = "focus_tasks")
data class FocusTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val priorityName: String = TaskPriority.NORMAL.name,
    val isCompleted: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis(),
    val completedAtMs: Long? = null
) {
    val priority: TaskPriority
        get() = runCatching { TaskPriority.valueOf(priorityName) }.getOrDefault(TaskPriority.NORMAL)
}

package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ui.home.TaskCategory
import com.example.ui.home.TaskStatus
import com.example.ui.home.WorkspaceTask

@Entity(tableName = "workspace_tasks")
data class WorkspaceTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String,
    val status: String,
    val dueLabel: String,
    val isCompleted: Boolean,
    val createdAt: Long = System.currentTimeMillis(),
)

fun WorkspaceTaskEntity.toDomain(): WorkspaceTask {
    val parsedStatus = runCatching { TaskStatus.valueOf(status) }.getOrDefault(TaskStatus.PENDING)
    val done = isCompleted || parsedStatus == TaskStatus.DONE
    return WorkspaceTask(
        id = id,
        title = title,
        category = runCatching { TaskCategory.valueOf(category) }.getOrDefault(TaskCategory.WORK),
        status = if (done) TaskStatus.DONE else parsedStatus,
        dueLabel = dueLabel,
        isCompleted = done,
    )
}

fun WorkspaceTask.toEntity(createdAt: Long = System.currentTimeMillis()): WorkspaceTaskEntity {
    val done = isCompleted || status == TaskStatus.DONE
    return WorkspaceTaskEntity(
        id = id,
        title = title,
        category = category.name,
        status = if (done) TaskStatus.DONE.name else status.name,
        dueLabel = dueLabel,
        isCompleted = done,
        createdAt = createdAt,
    )
}

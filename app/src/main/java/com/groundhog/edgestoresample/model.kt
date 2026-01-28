package com.groundhog.edgestoresample

import edgestore.BaseModel
import edgestore.annotation.Entity

/**
 * TaskProgress entity - tracks progress notes for tasks.
 */
@Entity
data class TaskProgress(
    val taskId: String,
    val note: String
) : BaseModel()

/**
 * Task entity - a simple serializable data class.
 * No ObjectBox annotations needed - edge-store handles storage internally.
 */
@Entity
data class Task(
    var name: String = ""
) : BaseModel()

/**
 * EdgeEntity descriptor for Task.
 * Used by EdgeStore for type-safe operations.
 */
object TaskEntity : edgestore.EdgeEntity<Task> {
    override val name: String = "task"
    override val clazz: Class<Task> = Task::class.java
}

/**
 * EdgeEntity descriptor for TaskProgress.
 */
object TaskProgressEntity : edgestore.EdgeEntity<TaskProgress> {
    override val name: String = "task_progress"
    override val clazz: Class<TaskProgress> = TaskProgress::class.java
}

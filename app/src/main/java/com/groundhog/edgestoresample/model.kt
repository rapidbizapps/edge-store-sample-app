package com.groundhog.edgestoresample

import edgestore.EdgeEntity
import edgestore.annotation.EdgeId
import edgestore.annotation.EdgeModel
import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Task entity - a simple serializable data class.
 * No ObjectBox annotations needed - edge-store handles storage internally.
 */
@EdgeModel
@Serializable
data class Task(
    @EdgeId
    val _id: String = UUID.randomUUID().toString(),
    var name: String = ""
)

/**
 * TaskProgress entity - tracks progress notes for tasks.
 */
@EdgeModel
@Serializable
data class TaskProgress(
    @EdgeId
    val _id: String = UUID.randomUUID().toString(),
    val taskId: String,
    val note: String
)

/**
 * EdgeEntity descriptor for Task.
 * Used by EdgeStore for type-safe operations.
 */
object TaskEntity : EdgeEntity<Task> {
    override val name: String = "task"
    override val clazz: Class<Task> = Task::class.java
}

/**
 * EdgeEntity descriptor for TaskProgress.
 */
object TaskProgressEntity : EdgeEntity<TaskProgress> {
    override val name: String = "task_progress"
    override val clazz: Class<TaskProgress> = TaskProgress::class.java
}

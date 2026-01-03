package com.example.edgestore

import edgestore.EdgeEntity
import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.Index
import kotlinx.serialization.Serializable

/**
 * Task domain model - represents a unit of work in the task management system.
 * This is an ObjectBox entity that EdgeStore will manage.
 */
@Entity
@Serializable
data class Task(
    @Id
    var id: Long = 0,           // ObjectBox auto-ID

    @Index
    val _id: String,             // Business identifier (indexed for queries)

    val title: String,
    val description: String,
    val priority: String,        // "low", "medium", "high"
    val createdAt: Long,
    val completedAt: Long? = null,
    val tags: List<String> = emptyList()
)

/**
 * EdgeEntity descriptor for Task - provides type-safe access to Task persistence.
 */
object TaskEntity : EdgeEntity<Task> {
    override val name: String = "task"
    override val clazz: Class<Task> = Task::class.java
}

/**
 * TaskProgress domain model - tracks progress events for tasks.
 * This is an ObjectBox entity that EdgeStore will manage.
 */
@Entity
@Serializable
data class TaskProgress(
    @Id
    var id: Long = 0,           // ObjectBox auto-ID

    @Index
    val _id: String,             // Business identifier (indexed for queries)

    @Index
    val taskId: String,          // Foreign key reference to Task._id (indexed for joins)

    val action: String,          // "created", "started", "completed", "paused", etc.
    val timestamp: Long,
    val metadata: Map<String, String> = emptyMap()
)

/**
 * EdgeEntity descriptor for TaskProgress - provides type-safe access to TaskProgress persistence.
 */
object TaskProgressEntity : EdgeEntity<TaskProgress> {
    override val name: String = "taskProgress"
    override val clazz: Class<TaskProgress> = TaskProgress::class.java
}

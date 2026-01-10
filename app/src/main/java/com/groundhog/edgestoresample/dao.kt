package com.groundhog.edgestoresample

import edgestore.Edge
import edgestore.EdgeContext
import edgestore.EdgeFilter
import edgestore.EntityDao
import edgestore.Op
import edgestore.util.JsonSerializer

/**
 * DAO for Task entities.
 * Provides type-safe CRUD operations using the EntityDao base class.
 */
object Tasks : EntityDao<Task>(Task::class, TaskEntity) {

    private val serializer = JsonSerializer()

    /**
     * Creates a new task with the given name.
     */
    fun create(name: String): Task {
        val task = Task(name = name)
        store().create(
            entity,
            serializer.serialize(task),
            EdgeContext(source = "ui")
        )
        return task
    }

    /**
     * Updates an existing task.
     */
    fun update(task: Task) {
        store().update(
            entity,
            task._id,
            serializer.serialize(task),
            EdgeContext(source = "ui")
        )
    }

    /**
     * Deletes a task by its ID.
     */
    fun delete(taskId: String) {
        store().delete(entity, taskId, EdgeContext(source = "ui"))
    }

    /**
     * Finds a task by name.
     */
    fun findByName(name: String): List<Task> =
        find(listOf(EdgeFilter("name", Op.EQ, name)))
}

/**
 * DAO for TaskProgress entities.
 */
object TaskProgresses : EntityDao<TaskProgress>(TaskProgress::class, TaskProgressEntity) {

    private val serializer = JsonSerializer()

    /**
     * Creates a new progress note for a task.
     */
    fun create(taskId: String, note: String): TaskProgress {
        val progress = TaskProgress(taskId = taskId, note = note)
        store().create(
            entity,
            serializer.serialize(progress),
            EdgeContext(source = "ui")
        )
        return progress
    }

    /**
     * Finds all progress entries for a specific task.
     */
    fun findByTaskId(taskId: String): List<TaskProgress> =
        find(listOf(EdgeFilter("taskId", Op.EQ, taskId)))

    /**
     * Deletes a progress entry.
     */
    fun delete(progressId: String) {
        store().delete(entity, progressId, EdgeContext(source = "ui"))
    }
}

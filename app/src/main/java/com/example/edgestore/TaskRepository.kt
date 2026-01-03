package com.example.edgestore

import android.util.Log
import edgestore.EdgeContext
import edgestore.EdgeFilter
import edgestore.EdgeStore
import edgestore.Op
import edgestore.util.JsonSerializer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Repository layer that wraps EdgeStore operations for the Task domain.
 * Provides a clean API for the UI layer while maintaining EdgeStore semantics.
 */
class TaskRepository(private val edgeStore: EdgeStore) {

    private val serializer = JsonSerializer()
    private val context = EdgeContext("ui", "user123")

    // ===== TASK OPERATIONS =====

    suspend fun createTask(title: String, description: String, priority: String = "medium"): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val task = Task(
                    _id = "task-${System.currentTimeMillis()}",
                    title = title,
                    description = description,
                    priority = priority,
                    createdAt = System.currentTimeMillis()
                )

                val payload = serializer.serialize(task)
                val taskId = edgeStore.create(TaskEntity, payload, context)

                Log.d("TaskRepository", "Created task: $taskId")
                Result.success(taskId)
            } catch (e: Exception) {
                Log.e("TaskRepository", "Failed to create task", e)
                Result.failure(e)
            }
        }

    suspend fun getAllTasks(): Result<List<Task>> = withContext(Dispatchers.IO) {
        try {
            val tasks = edgeStore.query(TaskEntity, emptyList())
            Result.success(tasks)
        } catch (e: Exception) {
            Log.e("TaskRepository", "Failed to get tasks", e)
            Result.failure(e)
        }
    }

    suspend fun updateTask(taskId: String, title: String, description: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                // First get the existing task
                val existingTasks = edgeStore.query(
                    TaskEntity,
                    listOf(EdgeFilter("_id", Op.EQ, taskId))
                )

                if (existingTasks.isEmpty()) {
                    return@withContext Result.failure(Exception("Task not found: $taskId"))
                }

                val updatedTask = existingTasks.first().copy(
                    title = title,
                    description = description
                )

                val payload = serializer.serialize(updatedTask)
                edgeStore.update(TaskEntity, taskId, payload, context)

                Log.d("TaskRepository", "Updated task: $taskId")
                Result.success(Unit)
            } catch (e: Exception) {
                Log.e("TaskRepository", "Failed to update task", e)
                Result.failure(e)
            }
        }

    suspend fun deleteTask(taskId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            edgeStore.delete(TaskEntity, taskId, context)
            Log.d("TaskRepository", "Deleted task: $taskId")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("TaskRepository", "Failed to delete task", e)
            Result.failure(e)
        }
    }

    // ===== TASK PROGRESS OPERATIONS =====

    suspend fun addTaskProgress(taskId: String, action: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val progress = TaskProgress(
                    _id = "progress-${System.currentTimeMillis()}",
                    taskId = taskId,
                    action = action,
                    timestamp = System.currentTimeMillis()
                )

                val payload = serializer.serialize(progress)
                val progressId = edgeStore.create(TaskProgressEntity, payload, context)

                Log.d("TaskRepository", "Added progress to task $taskId: $action")
                Result.success(progressId)
            } catch (e: Exception) {
                Log.e("TaskRepository", "Failed to add task progress", e)
                Result.failure(e)
            }
        }

    suspend fun getTaskProgress(taskId: String): Result<List<TaskProgress>> = withContext(Dispatchers.IO) {
        try {
            val progressList = edgeStore.query(
                TaskProgressEntity,
                listOf(EdgeFilter("taskId", Op.EQ, taskId))
            )
            // Sort by timestamp (most recent first)
            val sortedProgress = progressList.sortedByDescending { it.timestamp }
            Result.success(sortedProgress)
        } catch (e: Exception) {
            Log.e("TaskRepository", "Failed to get task progress", e)
            Result.failure(e)
        }
    }

    // ===== UTILITY METHODS =====

    suspend fun getTasksByPriority(priority: String): Result<List<Task>> = withContext(Dispatchers.IO) {
        try {
            val tasks = edgeStore.query(
                TaskEntity,
                listOf(EdgeFilter("priority", Op.EQ, priority))
            )
            Result.success(tasks)
        } catch (e: Exception) {
            Log.e("TaskRepository", "Failed to get tasks by priority", e)
            Result.failure(e)
        }
    }

    suspend fun getTasksWithTag(tag: String): Result<List<Task>> = withContext(Dispatchers.IO) {
        try {
            val tasks = edgeStore.query(
                TaskEntity,
                listOf(EdgeFilter("tags", Op.IN, tag))
            )
            Result.success(tasks)
        } catch (e: Exception) {
            Log.e("TaskRepository", "Failed to get tasks with tag", e)
            Result.failure(e)
        }
    }
}

package com.groundhog.edgestoresample

import android.util.Log

/**
 * Repository layer that delegates to DAOs.
 * Provides logging and can be extended with additional business logic.
 */
class TasksRepository {

    fun getTasks(): List<Task> = Tasks.findAll()

    fun createTask(name: String): Task {
        val task = Tasks.create(name)
        Log.d(TAG, "Created task ${task._id} with name=$name")
        return task
    }

    fun updateTask(task: Task) {
        Tasks.update(task)
        Log.d(TAG, "Updated task ${task._id} to name=${task.name}")
    }

    fun deleteTask(taskId: String) {
        Tasks.delete(taskId)
        Log.d(TAG, "Deleted task $taskId")
    }

    fun addProgress(taskId: String, note: String): TaskProgress {
        val progress = TaskProgresses.create(taskId, note)
        Log.d(TAG, "Added progress ${progress._id} for task=$taskId")
        return progress
    }

    fun getProgressFor(taskId: String): List<TaskProgress> =
        TaskProgresses.findByTaskId(taskId)

    companion object {
        private const val TAG = "TasksRepository"
    }
}

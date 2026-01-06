package com.groundhog.edgestoresample

import android.util.Log
import com.groundhog.edgestore.EdgeStore

class TasksRepository(private val store: EdgeStore) {
    private val tasksCollection = "tasks"
    private val progressCollection = "progress"

    fun getTasks(): List<Task> = store.getAll(tasksCollection, Task.serializer())

    fun createTask(name: String): Task {
        val task = Task(name = name)
        val saved = store.save(tasksCollection, task, Task.serializer())
        Log.d(TAG, "Created task ${'$'}{saved.id} with name=${'$'}name")
        return saved
    }

    fun updateTask(task: Task): Task {
        val updated = store.save(tasksCollection, task, Task.serializer())
        Log.d(TAG, "Updated task ${'$'}{updated.id} to name=${'$'}{updated.name}")
        return updated
    }

    fun deleteTask(taskId: String) {
        store.delete(tasksCollection, taskId, Task.serializer())
        Log.d(TAG, "Deleted task ${'$'}taskId")
    }

    fun addProgress(taskId: String, note: String): TaskProgress {
        val progress = TaskProgress(taskId = taskId, note = note)
        val saved = store.save(progressCollection, progress, TaskProgress.serializer())
        Log.d(TAG, "Added progress ${'$'}{saved.id} for task=${'$'}taskId")
        return saved
    }

    fun getProgressFor(taskId: String): List<TaskProgress> =
        store.getAll(progressCollection, TaskProgress.serializer()).filter { it.taskId == taskId }

    companion object {
        private const val TAG = "TasksRepository"
    }
}

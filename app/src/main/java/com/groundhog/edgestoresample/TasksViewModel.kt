package com.groundhog.edgestoresample

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.groundhog.edgestore.EdgeStoreInitializer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TasksViewModel(private val repository: TasksRepository) : ViewModel() {

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks

    private val _selectedTaskId = MutableStateFlow<String?>(null)
    val selectedTaskId: StateFlow<String?> = _selectedTaskId

    private val _progress = MutableStateFlow<List<TaskProgress>>(emptyList())
    val progress: StateFlow<List<TaskProgress>> = _progress

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch(Dispatchers.IO) {
            val allTasks = repository.getTasks()
            _tasks.value = allTasks
            _selectedTaskId.value?.let { selectTask(it) }
        }
    }

    fun createTask(name: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.createTask(name)
            refresh()
        }
    }

    fun updateTask(id: String, newName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val task = repository.getTasks().firstOrNull { it.id == id } ?: return@launch
            task.name = newName
            repository.updateTask(task)
            refresh()
        }
    }

    fun deleteTask(id: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTask(id)
            if (_selectedTaskId.value == id) {
                _selectedTaskId.value = null
                _progress.value = emptyList()
            }
            refresh()
        }
    }

    fun selectTask(id: String) {
        _selectedTaskId.value = id
        viewModelScope.launch(Dispatchers.IO) {
            _progress.value = repository.getProgressFor(id)
        }
    }

    fun addProgress(note: String) {
        val taskId = _selectedTaskId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.addProgress(taskId, note)
            _progress.value = repository.getProgressFor(taskId)
        }
    }

    companion object {
        fun factory(): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val store = EdgeStoreInitializer.store("tasks")
                val repository = TasksRepository(store)
                @Suppress("UNCHECKED_CAST")
                return TasksViewModel(repository) as T
            }
        }
    }
}

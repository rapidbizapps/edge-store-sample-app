package com.groundhog.edgestoresample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.groundhog.edgestoresample.Task
import com.groundhog.edgestoresample.TaskProgress

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: TasksViewModel = viewModel(factory = TasksViewModel.factory())
            val tasks by viewModel.tasks.collectAsState()
            val selectedTaskId by viewModel.selectedTaskId.collectAsState()
            val progress by viewModel.progress.collectAsState()

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Edge Store Tasks",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CreateTaskSection(onCreate = viewModel::createTask)
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Tasks", style = MaterialTheme.typography.titleMedium)
                    TaskList(
                        tasks = tasks,
                        onSelect = viewModel::selectTask,
                        onDelete = viewModel::deleteTask,
                        onUpdate = { id, name -> viewModel.updateTask(id, name) },
                        selectedId = selectedTaskId
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (selectedTaskId != null) {
                        Text(
                            "Progress for selected task",
                            style = MaterialTheme.typography.titleMedium
                        )
                        ProgressSection(
                            progress = progress,
                            onAdd = { note -> viewModel.addProgress(note) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateTaskSection(onCreate: (String) -> Unit) {
    val text = remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = text.value,
            onValueChange = { text.value = it },
            label = { Text("Task name") }
        )
        Button(onClick = {
            if (text.value.isNotBlank()) {
                onCreate(text.value); text.value = ""
            }
        }) {
            Text("Create Task")
        }
    }
}

@Composable
private fun TaskList(
    tasks: List<Task>,
    onSelect: (String) -> Unit,
    onDelete: (String) -> Unit,
    onUpdate: (String, String) -> Unit,
    selectedId: String?
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(tasks) { task ->
            TaskRow(
                task = task,
                onSelect = onSelect,
                onDelete = onDelete,
                onUpdate = onUpdate,
                selected = selectedId == task._id
            )
        }
    }
}

@Composable
private fun TaskRow(
    task: Task,
    onSelect: (String) -> Unit,
    onDelete: (String) -> Unit,
    onUpdate: (String, String) -> Unit,
    selected: Boolean
) {
    val updatedName = remember(task._id) { mutableStateOf(task.name) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    task.name ?: "",
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
                Text("ID: ${task._id}", style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = { onSelect(task._id) }) { Text(if (selected) "Selected" else "Select") }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                modifier = Modifier.weight(1f),
                value = updatedName.value ?: "",
                onValueChange = { updatedName.value = it },
                label = { Text("Update name") }
            )
            Button(onClick = { onUpdate(task._id, updatedName.value ?: "") }) { Text("Save") }
            Button(onClick = { onDelete(task._id) }) { Text("Delete") }
        }
    }
}

@Composable
private fun ProgressSection(progress: List<TaskProgress>, onAdd: (String) -> Unit) {
    val note = remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = note.value,
            onValueChange = { note.value = it },
            label = { Text("Progress note") }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (note.value.isNotBlank()) {
                    onAdd(note.value); note.value = ""
                }
            }) {
                Text("Add Progress")
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(progress) { item ->
                Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(item.note ?: "")
                        Text("Progress id: ${item._id}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

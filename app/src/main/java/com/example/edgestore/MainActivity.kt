package com.example.edgestore

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.edgestore.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var taskRepository: TaskRepository
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize EdgeStore and Repository
        val app = application as EdgeStoreApplication
        val edgeStore = app.edgeStoreInitializer.getOrCreate("tasks")
        taskRepository = TaskRepository(edgeStore)

        // Setup RecyclerView
        taskAdapter = TaskAdapter()
        binding.tasksRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }

        // Setup click listeners
        binding.addTaskButton.setOnClickListener { showAddTaskDialog() }

        // Load initial data
        loadTasks()
    }

    private fun loadTasks() {
        lifecycleScope.launch {
            taskRepository.getAllTasks().fold(
                onSuccess = { tasks ->
                    taskAdapter.updateTasks(tasks)
                    if (tasks.isEmpty()) {
                        binding.tasksRecyclerView.visibility = View.GONE
                        // Could show empty state here
                    } else {
                        binding.tasksRecyclerView.visibility = View.VISIBLE
                    }
                },
                onFailure = { error ->
                    Toast.makeText(this@MainActivity, "Failed to load tasks: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun showAddTaskDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val titleEditText = dialogView.findViewById<EditText>(R.id.taskTitleEditText)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.taskDescriptionEditText)

        AlertDialog.Builder(this)
            .setTitle("Add Task")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val title = titleEditText.text.toString()
                val description = descriptionEditText.text.toString()
                if (title.isNotBlank()) {
                    addTask(title, description)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addTask(title: String, description: String) {
        lifecycleScope.launch {
            taskRepository.createTask(title, description).fold(
                onSuccess = { taskId ->
                    Toast.makeText(this@MainActivity, "Task created!", Toast.LENGTH_SHORT).show()
                    loadTasks() // Refresh list
                },
                onFailure = { error ->
                    Toast.makeText(this@MainActivity, "Failed to create task: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun showEditTaskDialog(task: Task) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_task, null)
        val titleEditText = dialogView.findViewById<EditText>(R.id.taskTitleEditText)
        val descriptionEditText = dialogView.findViewById<EditText>(R.id.taskDescriptionEditText)

        titleEditText.setText(task.title)
        descriptionEditText.setText(task.description)

        AlertDialog.Builder(this)
            .setTitle("Edit Task")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val title = titleEditText.text.toString()
                val description = descriptionEditText.text.toString()
                if (title.isNotBlank()) {
                    updateTask(task._id, title, description)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateTask(taskId: String, title: String, description: String) {
        lifecycleScope.launch {
            taskRepository.updateTask(taskId, title, description).fold(
                onSuccess = {
                    Toast.makeText(this@MainActivity, "Task updated!", Toast.LENGTH_SHORT).show()
                    loadTasks() // Refresh list
                },
                onFailure = { error ->
                    Toast.makeText(this@MainActivity, "Failed to update task: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    private fun deleteTask(taskId: String) {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete this task?")
            .setPositiveButton("Delete") { _, _ ->
                lifecycleScope.launch {
                    taskRepository.deleteTask(taskId).fold(
                        onSuccess = {
                            Toast.makeText(this@MainActivity, "Task deleted!", Toast.LENGTH_SHORT).show()
                            loadTasks() // Refresh list
                        },
                        onFailure = { error ->
                            Toast.makeText(this@MainActivity, "Failed to delete task: ${error.message}", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddProgressDialog(taskId: String) {
        val actions = arrayOf("started", "in progress", "completed", "paused", "cancelled")
        AlertDialog.Builder(this)
            .setTitle("Add Progress")
            .setItems(actions) { _, which ->
                val action = actions[which]
                addTaskProgress(taskId, action)
            }
            .show()
    }

    private fun addTaskProgress(taskId: String, action: String) {
        lifecycleScope.launch {
            taskRepository.addTaskProgress(taskId, action).fold(
                onSuccess = { progressId ->
                    Toast.makeText(this@MainActivity, "Progress added!", Toast.LENGTH_SHORT).show()
                    loadTasks() // Refresh list to show updated progress
                },
                onFailure = { error ->
                    Toast.makeText(this@MainActivity, "Failed to add progress: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    // RecyclerView Adapter for Tasks
    inner class TaskAdapter : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

        private var tasks = listOf<Task>()
        private val expandedPositions = mutableSetOf<Int>()

        fun updateTasks(newTasks: List<Task>) {
            tasks = newTasks
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_task, parent, false)
            return TaskViewHolder(view)
        }

        override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
            val task = tasks[position]
            holder.bind(task, position)
        }

        override fun getItemCount() = tasks.size

        inner class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val titleTextView: TextView = itemView.findViewById(R.id.taskTitleTextView)
            private val descriptionTextView: TextView = itemView.findViewById(R.id.taskDescriptionTextView)
            private val priorityTextView: TextView = itemView.findViewById(R.id.taskPriorityTextView)
            private val progressRecyclerView: RecyclerView = itemView.findViewById(R.id.progressRecyclerView)

            fun bind(task: Task, position: Int) {
                titleTextView.text = task.title
                descriptionTextView.text = task.description
                priorityTextView.text = task.priority.uppercase()

                // Set priority color
                val priorityColor = when (task.priority.lowercase()) {
                    "high" -> android.R.color.holo_red_dark
                    "medium" -> android.R.color.holo_orange_dark
                    "low" -> android.R.color.holo_green_dark
                    else -> android.R.color.darker_gray
                }
                priorityTextView.setBackgroundColor(resources.getColor(priorityColor))

                // Setup progress RecyclerView
                val isExpanded = expandedPositions.contains(position)
                progressRecyclerView.visibility = if (isExpanded) View.VISIBLE else View.GONE

                if (isExpanded) {
                    lifecycleScope.launch {
                        taskRepository.getTaskProgress(task._id).fold(
                            onSuccess = { progressList ->
                                val progressAdapter = ProgressAdapter(progressList)
                                progressRecyclerView.apply {
                                    layoutManager = LinearLayoutManager(itemView.context)
                                    adapter = progressAdapter
                                }
                            },
                            onFailure = { /* Handle error silently */ }
                        )
                    }
                }

                // Click listeners
                itemView.findViewById<View>(R.id.addProgressButton).setOnClickListener {
                    showAddProgressDialog(task._id)
                }

                itemView.findViewById<View>(R.id.editButton).setOnClickListener {
                    showEditTaskDialog(task)
                }

                itemView.findViewById<View>(R.id.deleteButton).setOnClickListener {
                    deleteTask(task._id)
                }

                // Toggle progress visibility
                itemView.setOnClickListener {
                    if (expandedPositions.contains(position)) {
                        expandedPositions.remove(position)
                    } else {
                        expandedPositions.add(position)
                    }
                    notifyItemChanged(position)
                }
            }
        }
    }

    // RecyclerView Adapter for Task Progress
    inner class ProgressAdapter(private val progressList: List<TaskProgress>) :
        RecyclerView.Adapter<ProgressAdapter.ProgressViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProgressViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_progress, parent, false)
            return ProgressViewHolder(view)
        }

        override fun onBindViewHolder(holder: ProgressViewHolder, position: Int) {
            holder.bind(progressList[position])
        }

        override fun getItemCount() = progressList.size

        inner class ProgressViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val actionTextView: TextView = itemView.findViewById(R.id.progressActionTextView)
            private val timestampTextView: TextView = itemView.findViewById(R.id.progressTimestampTextView)

            fun bind(progress: TaskProgress) {
                actionTextView.text = progress.action
                timestampTextView.text = formatTimestamp(progress.timestamp)
            }

            private fun formatTimestamp(timestamp: Long): String {
                val sdf = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
                return sdf.format(Date(timestamp))
            }
        }
    }
}

package com.example.tasktracker.view

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tasktracker.R
import com.example.tasktracker.viewmodel.TaskViewModel
import com.example.tasktracker.model.Task
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private val viewModel: TaskViewModel by viewModels()
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)



        // 1. Setup the Toolbar (The Navigation Bar)
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Tasks"

        val rv = findViewById<RecyclerView>(R.id.recyclerView)
        // Inside onCreate
        val progressBar = findViewById<android.widget.ProgressBar>(R.id.progressBar)

        viewModel.isLoading.observe(this) { loading ->
            if (loading) {
                progressBar.visibility = android.view.View.VISIBLE
                rv.visibility = android.view.View.GONE // Optional: Hide list while loading
            } else {
                progressBar.visibility = android.view.View.GONE
                rv.visibility = android.view.View.VISIBLE
            }
        }

        // 2. Setup Adapter
        adapter = TaskAdapter(
            tasks = emptyList(),
            onItemClick = { clickedTask ->
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("TASK_EXTRA", clickedTask)
                startActivity(intent)
            },
            onDeleteClick = { task -> showDeleteConfirmation(task) },
            onEditClick = { task -> showEditTaskDialog(task) }

        )


        val fabAdd = findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAdd)
        fabAdd.setOnClickListener {
            showAddTaskDialog() // This makes the blue button work!
        }

        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        // 3. Observe State
        viewModel.tasks.observe(this) { taskList ->
            adapter.updateData(taskList)
        }
        viewModel.refreshTasks()
    }

    // Add this function to your MainActivity class
    private fun showDeleteConfirmation(task: com.example.tasktracker.model.Task) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Delete Task?")
            .setMessage("Are you sure you want to delete \"${task.title}\"?")
            .setNegativeButton("Cancel", null) // Does nothing, just closes
            .setPositiveButton("Delete") { _, _ ->
                // If they click Delete, tell the ViewModel to remove it
                viewModel.deleteTask(task)
            }
            .show()
    }

    // 4. Inflate the Menu (The top "+" icon)
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    // 5. Handle clicks on the top bar icons
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showAddTaskDialog() {
        val input = EditText(this)
        input.hint = "Task name"

        // 1. Create the dialog
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("New Task")
            .setView(input)
            .setPositiveButton("Add", null) // Set to null first to override behavior
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        // 2. Override the "Add" button click listener
        dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val taskTitle = input.text.toString().trim()

            if (taskTitle.isEmpty()) {
                // Validation: Show error and do NOT close dialog
                input.error = "Please enter a name"
            } else {
                // Success: Add task and close dialog
                viewModel.addTask(taskTitle)
                dialog.dismiss()
            }
        }
    }

    // Ensure the parameter uses YOUR Task model
    private fun showEditTaskDialog(task: com.example.tasktracker.model.Task) {
        val input = EditText(this)
        input.setText(task.title) // This will work now!
        input.setSelection(input.text.length)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Edit Task")
            .setView(input)
            .setPositiveButton("Update", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.show()

        dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener {
            val newTitle = input.text.toString().trim()
            if (newTitle.isEmpty()) {
                input.error = "Title cannot be empty"
            } else {
                // This will also work now!
                viewModel.editTask(task.id, newTitle)
                dialog.dismiss()
            }
        }
    }
}
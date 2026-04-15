package com.example.tasktracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.tasktracker.model.Task
import com.example.tasktracker.repository.TaskRepository

// We change to AndroidViewModel to get access to 'application' context for SharedPreferences
class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TaskRepository(application.applicationContext)
    private val _tasks = MutableLiveData<MutableList<Task>>()
    val tasks: LiveData<MutableList<Task>> = _tasks
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    init {
        // Phase 3: Load existing tasks from SharedPreferences when ViewModel is created
        _tasks.value = repository.loadTasks()
    }

    fun addTask(title: String) {
        if (title.isBlank()) return

        val newTask = Task(
            id = System.currentTimeMillis(),
            title = title,
            description = "This is a detailed description for $title created on ${System.currentTimeMillis()}"
        )

        val currentList = _tasks.value ?: mutableListOf()
        currentList.add(newTask)

        // Update the LiveData (State)
        _tasks.value = currentList

        // Phase 3: Persistence - Save the updated list
        repository.saveTasks(currentList)
    }

    fun deleteTask(task: Task) {
        val currentList = _tasks.value ?: mutableListOf()

        // Remove the task that matches the ID
        currentList.removeAll { it.id == task.id }

        // Post the updated list back to the UI
        _tasks.value = currentList

        // Persistence: Save the smaller list so it stays deleted
        repository.saveTasks(currentList)
    }

    fun editTask(taskId: Long, newTitle: String) {
        val currentList = _tasks.value ?: mutableListOf()

        // Find the index of the task we want to change
        val index = currentList.indexOfFirst { it.id == taskId }

        if (index != -1) {
            // Create a copy of the task with the updated title
            val updatedTask = currentList[index].copy(title = newTitle)
            currentList[index] = updatedTask

            // Update the LiveData and Save to storage
            _tasks.value = currentList
            repository.saveTasks(currentList)
        }
    }

    fun refreshTasks() {
        _isLoading.value = true // 1. Start loading
        repository.fetchTasksFromServer { networkTasks ->
            _isLoading.postValue(false) // 2. Stop loading when internet returns

            if (networkTasks != null) {
                _tasks.postValue(networkTasks.toMutableList())
                repository.saveTasks(networkTasks)
            } else {
                _tasks.postValue(repository.loadTasks())
            }
        }
    }
}
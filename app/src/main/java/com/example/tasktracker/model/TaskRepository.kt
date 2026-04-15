package com.example.tasktracker.repository

import android.content.Context
import com.example.tasktracker.model.Task
import com.example.tasktracker.network.RetrofitClient
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TaskRepository(context: Context) {

    private val apiService = RetrofitClient.instance
    private val sharedPreferences = context.getSharedPreferences("task_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    // Save to Local Memory
    fun saveTasks(tasks: List<Task>) {
        val json = gson.toJson(tasks)
        sharedPreferences.edit().putString("task_list", json).apply()
    }

    // Load from Local Memory
    fun loadTasks(): MutableList<Task> {
        val json = sharedPreferences.getString("task_list", null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<Task>>() {}.type
        return gson.fromJson(json, type)
    }

    // Fetch from Internet
    fun fetchTasksFromServer(onResult: (List<Task>?) -> Unit) {
        apiService.getTasks().enqueue(object : Callback<List<Task>> {
            override fun onResponse(call: Call<List<Task>>, response: Response<List<Task>>) {
                if (response.isSuccessful) onResult(response.body()) else onResult(null)
            }
            override fun onFailure(call: Call<List<Task>>, t: Throwable) {
                onResult(null)
            }
        })
    }
}
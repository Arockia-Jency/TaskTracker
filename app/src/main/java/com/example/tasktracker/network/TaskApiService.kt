package com.example.tasktracker.network


import com.example.tasktracker.model.Task
import retrofit2.Call
import retrofit2.http.*

interface TaskApiService {

    // 1. Get all tasks from the server
    @GET("tasks")
    fun getTasks(): Call<List<Task>>

    // 2. Send a new task to the server
    @POST("tasks")
    fun addTask(@Body task: Task): Call<Task>

    // 3. Update an existing task (Edit)
    @PUT("tasks/{id}")
    fun updateTask(@Path("id") id: Long, @Body task: Task): Call<Task>

    // 4. Delete a task
    @DELETE("tasks/{id}")
    fun deleteTask(@Path("id") id: Long): Call<Unit>
}
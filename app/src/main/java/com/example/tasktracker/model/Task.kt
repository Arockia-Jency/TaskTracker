package com.example.tasktracker.model
import java.io.Serializable

data class Task(
    val id:Long,
    val title: String,
    val description: String,
    var isCompleted: Boolean = false
): Serializable

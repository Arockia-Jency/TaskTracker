package com.example.tasktracker.view

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.tasktracker.R
import com.example.tasktracker.model.Task

class TaskAdapter(
    private var tasks: List<Task>,
    private val onItemClick: (Task) -> Unit,   // 1st Parameter
    private val onDeleteClick: (Task) -> Unit,  // 2nd Parameter (ADD THIS)
    private val onEditClick: (Task) -> Unit  // 2nd Parameter (ADD THIS)
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTaskTitle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.tvTitle.text = task.title

//        // Entire row click (Goes to Details)
//        holder.itemView.setOnClickListener {
//            onItemClick(task)
//        }
        holder.tvTitle.setOnClickListener {
            onEditClick(task)
        }

       // Logic for the View Icon (Navigation)
        val btnView = holder.itemView.findViewById<android.widget.ImageButton>(R.id.btnView)
        btnView.setOnClickListener {
            onItemClick(task) // This triggers the navigation in MainActivity
        }

        // Specific Delete Button click
        val btnDelete = holder.itemView.findViewById<android.widget.ImageButton>(R.id.btnDelete)
        btnDelete.setOnClickListener {
            onDeleteClick(task) // This calls the deleteTask function in ViewModel
        }
    }

    override fun getItemCount(): Int = tasks.size

    fun updateData(newTasks: List<Task>) {
        this.tasks = newTasks
        notifyDataSetChanged()
    }
}
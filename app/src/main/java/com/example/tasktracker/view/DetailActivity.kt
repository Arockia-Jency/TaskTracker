package com.example.tasktracker.view

import android.os.Bundle
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.tasktracker.R
import com.example.tasktracker.model.Task

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // 1. Setup Toolbar as Action Bar
        val toolbar = findViewById<Toolbar>(R.id.toolbarDetail)
        setSupportActionBar(toolbar)

        // Enable the Back Arrow
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Task Details"

        val tvTitle = findViewById<TextView>(R.id.tvDetailTitle)
        val tvDesc = findViewById<TextView>(R.id.tvDetailDesc)

        val task = intent.getSerializableExtra("TASK_EXTRA") as? Task

        task?.let {
            tvTitle.text = it.title
            tvDesc.text = it.description
        }
    }

    // 2. Handle the Back Arrow Click
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish() // This takes you back to MainActivity
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
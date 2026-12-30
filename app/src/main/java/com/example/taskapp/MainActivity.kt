package com.example.taskapp

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MainActivity : Activity() {

    private val scope = MainScope()
    private lateinit var taskRepository: TaskRepository
    private lateinit var emptyView: TextView
    private lateinit var taskListView: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private var sampleCounter = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        taskRepository = (application as TaskApplication).appContainer.taskRepository
        emptyView = findViewById(R.id.empty_state)
        taskListView = findViewById(R.id.task_list)
        val addSampleButton: Button = findViewById(R.id.add_sample_button)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        taskListView.adapter = adapter

        addSampleButton.setOnClickListener {
            taskRepository.createTask(
                title = "Sample task #${sampleCounter++}",
                content = "Added manually inside the app",
            )
        }

        scope.launch {
            taskRepository.tasks.collect { tasks ->
                val rows = tasks.map { task ->
                    val title = task.title.ifEmpty { "(Untitled task)" }
                    if (task.description.isNotEmpty()) "$title\n${task.description}" else title
                }
                adapter.clear()
                adapter.addAll(rows)
                adapter.notifyDataSetChanged()

                val isEmpty = tasks.isEmpty()
                emptyView.visibility = if (isEmpty) View.VISIBLE else View.GONE
                taskListView.visibility = if (isEmpty) View.GONE else View.VISIBLE
            }
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}

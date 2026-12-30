package com.example.taskapp

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

data class TaskEntity(
    val id: String,
    val title: String,
    val description: String,
)

class TaskRepository {
    private val lock = Any()
    private val items = mutableListOf<TaskEntity>()
    private val _tasks = MutableStateFlow<List<TaskEntity>>(emptyList())

    val tasks: StateFlow<List<TaskEntity>> = _tasks.asStateFlow()

    fun createTask(title: String?, content: String?): String {
        val id = UUID.randomUUID().toString()
        val task = TaskEntity(
            id = id,
            title = title?.trim().orEmpty(),
            description = content?.trim().orEmpty(),
        )
        synchronized(lock) {
            items.add(0, task)
            _tasks.value = items.toList()
        }
        return id
    }

    fun getTask(id: String): TaskEntity? = synchronized(lock) {
        items.firstOrNull { it.id == id }
    }

    fun getRecentTasks(limit: Int): List<TaskEntity> = synchronized(lock) {
        items.take(limit)
    }
}

package com.example.taskapp

class AppContainer {
    val taskRepository: TaskRepository by lazy { TaskRepository() }
}

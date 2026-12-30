package com.example.taskapp

import android.app.Application

class TaskApplication : Application() {
    val appContainer: AppContainer by lazy { AppContainer() }
}

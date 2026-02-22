package com.example.pomodoroapp

import android.app.Application
import com.example.pomodoroapp.data.local.AppDatabase
import com.example.pomodoroapp.data.repository.TaskRepository

class PomodoroApplication : Application() {
    val repository: TaskRepository by lazy {
        TaskRepository(AppDatabase.get(this).taskDao())
    }
}

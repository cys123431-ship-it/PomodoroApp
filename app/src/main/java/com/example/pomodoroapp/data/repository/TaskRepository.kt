package com.example.pomodoroapp.data.repository

import com.example.pomodoroapp.data.local.dao.TaskDao
import com.example.pomodoroapp.data.local.entity.Task
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {
    fun observeAll(): Flow<List<Task>> = dao.observeAll()
    suspend fun getById(id: Long): Task? = dao.getById(id)
    suspend fun insert(task: Task): Long = dao.insert(task)
    suspend fun update(task: Task) = dao.update(task)
    suspend fun delete(task: Task) = dao.delete(task)
}

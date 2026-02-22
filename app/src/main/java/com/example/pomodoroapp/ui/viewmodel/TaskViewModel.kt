package com.example.pomodoroapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.pomodoroapp.data.local.entity.Task
import com.example.pomodoroapp.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

enum class StatsRange { WEEK, MONTH }

data class StatsUiState(
    val completed: Int = 0,
    val pending: Int = 0,
    val progress: Float = 0f,
    val focusRate: Float = 0f,
    val completionRate: Float = 0f,
    val consistencyRate: Float = 0f
)

class TaskViewModel(private val repo: TaskRepository) : ViewModel() {
    private val zone = ZoneId.systemDefault()

    private val _all = MutableStateFlow<List<Task>>(emptyList())
    val all: StateFlow<List<Task>> = _all.asStateFlow()

    val searchQuery = MutableStateFlow("")
    val selectedDate = MutableStateFlow(LocalDate.now())
    val calendarMonth = MutableStateFlow(YearMonth.now())
    val statsRange = MutableStateFlow(StatsRange.WEEK)

    init {
        viewModelScope.launch {
            repo.observeAll().collect { _all.value = it }
        }
    }

    val homeTasks: StateFlow<List<Task>> = combine(_all, searchQuery) { tasks, query ->
        if (query.isBlank()) tasks
        else tasks.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedDateTasks: StateFlow<List<Task>> = combine(_all, selectedDate) { tasks, day ->
        tasks.filter { millisToDate(it.date) == day }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthDotDays: StateFlow<Set<Int>> = combine(_all, calendarMonth) { tasks, ym ->
        tasks.map { millisToDate(it.date) }
            .filter { it.year == ym.year && it.monthValue == ym.monthValue }
            .map { it.dayOfMonth }
            .toSet()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val stats: StateFlow<StatsUiState> = combine(_all, statsRange, selectedDate) { tasks, range, anchor ->
        val filtered = when (range) {
            StatsRange.WEEK -> {
                val start = anchor.minusDays(6)
                tasks.filter {
                    val d = millisToDate(it.date)
                    !d.isBefore(start) && !d.isAfter(anchor)
                }
            }
            StatsRange.MONTH -> {
                tasks.filter {
                    val d = millisToDate(it.date)
                    d.year == anchor.year && d.monthValue == anchor.monthValue
                }
            }
        }

        val completed = filtered.count { it.isCompleted }
        val pending = filtered.size - completed
        val progress = if (filtered.isEmpty()) 0f else completed.toFloat() / filtered.size

        val totalTarget = filtered.sumOf { it.pomodoroTargetCount.coerceAtLeast(0) }
        val totalDone = filtered.sumOf { it.pomodoroCompletedCount.coerceAtLeast(0) }
        val focusRate = if (totalTarget == 0) 0f else (totalDone.toFloat() / totalTarget).coerceIn(0f, 1f)
        val completionRate = progress

        val consistencyRate = if (filtered.isEmpty()) {
            0f
        } else {
            val activeDays = filtered.map { millisToDate(it.date) }.distinct().size
            (activeDays.toFloat() / when (range) {
                StatsRange.WEEK -> 7f
                StatsRange.MONTH -> 30f
            }).coerceIn(0f, 1f)
        }

        StatsUiState(
            completed = completed,
            pending = pending,
            progress = progress,
            focusRate = focusRate,
            completionRate = completionRate,
            consistencyRate = consistencyRate
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StatsUiState())

    fun addTask(title: String, description: String, category: String, date: LocalDate, target: Int) {
        viewModelScope.launch {
            repo.insert(
                Task(
                    title = title,
                    description = description,
                    date = date.atStartOfDay(zone).toInstant().toEpochMilli(),
                    category = category,
                    pomodoroTargetCount = target.coerceAtLeast(1)
                )
            )
        }
    }

    fun toggleCompleted(task: Task, checked: Boolean) {
        viewModelScope.launch {
            repo.update(task.copy(isCompleted = checked))
        }
    }

    fun incrementPomodoro(task: Task) {
        viewModelScope.launch {
            repo.update(task.copy(pomodoroCompletedCount = task.pomodoroCompletedCount + 1))
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch { repo.update(task) }
    }

    fun prevMonth() {
        calendarMonth.value = calendarMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        calendarMonth.value = calendarMonth.value.plusMonths(1)
    }

    private fun millisToDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    class Factory(private val repo: TaskRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TaskViewModel(repo) as T
        }
    }
}

package com.example.pomodoroapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TimerUiState(
    val isRunning: Boolean = false,
    val isBreak: Boolean = false,
    val sessionIndex: Int = 1,
    val totalSessions: Int = 5,
    val workSec: Int = 25 * 60,
    val breakSec: Int = 5 * 60,
    val remainSec: Int = 25 * 60,
    val doneAll: Boolean = false
)

class TimerViewModel : ViewModel() {
    private var tickerJob: Job? = null

    private val _state = MutableStateFlow(TimerUiState())
    val state: StateFlow<TimerUiState> = _state.asStateFlow()

    fun toggleStartPause() {
        if (_state.value.doneAll) reset()
        if (_state.value.isRunning) pause() else start()
    }

    fun reset() {
        tickerJob?.cancel()
        val s = _state.value
        _state.value = s.copy(
            isRunning = false,
            isBreak = false,
            remainSec = s.workSec,
            doneAll = false
        )
    }

    fun stop() {
        tickerJob?.cancel()
        val s = _state.value
        _state.value = s.copy(
            isRunning = false,
            remainSec = if (s.isBreak) s.breakSec else s.workSec,
            doneAll = false
        )
    }

    private fun start() {
        if (_state.value.isRunning) return
        _state.value = _state.value.copy(isRunning = true)
        tickerJob = viewModelScope.launch {
            while (_state.value.isRunning) {
                delay(1000)
                val cur = _state.value
                if (!cur.isRunning) break
                if (cur.remainSec > 0) {
                    _state.value = cur.copy(remainSec = cur.remainSec - 1)
                } else {
                    onPhaseFinished()
                }
            }
        }
    }

    private fun pause() {
        tickerJob?.cancel()
        _state.value = _state.value.copy(isRunning = false)
    }

    private fun onPhaseFinished() {
        val s = _state.value
        if (!s.isBreak) {
            _state.value = s.copy(isBreak = true, remainSec = s.breakSec)
            return
        }

        if (s.sessionIndex >= s.totalSessions) {
            tickerJob?.cancel()
            _state.value = s.copy(isRunning = false, doneAll = true, remainSec = 0)
            return
        }

        _state.value = s.copy(
            isBreak = false,
            sessionIndex = s.sessionIndex + 1,
            remainSec = s.workSec
        )
    }
}

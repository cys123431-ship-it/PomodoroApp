package com.example.pomodoroapp.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.pomodoroapp.ui.viewmodel.TimerViewModel

@Composable
fun TimerScreen(vm: TimerViewModel) {
    val state = vm.state.collectAsState().value
    val totalSec = if (state.isBreak) state.breakSec else state.workSec
    val progress = 1f - (state.remainSec.toFloat() / totalSec.coerceAtLeast(1))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(280.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color(0xFFE8F5EE),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 24f)
                )
                drawArc(
                    color = Emerald,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 24f, cap = StrokeCap.Round)
                )
            }
            Text(text = formatSec(state.remainSec))
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("${state.sessionIndex} of ${state.totalSessions} session")
        Text(if (state.isBreak) "Take a break for 5 minute" else "Focus time")

        Spacer(modifier = Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = vm::reset) { Text("Reset") }
            Button(
                onClick = vm::toggleStartPause,
                colors = ButtonDefaults.buttonColors(containerColor = Emerald)
            ) {
                Text(if (state.isRunning) "Pause" else "Play")
            }
            OutlinedButton(onClick = vm::stop) { Text("Stop") }
        }
    }
}

private fun formatSec(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return "%02d:%02d".format(m, s)
}

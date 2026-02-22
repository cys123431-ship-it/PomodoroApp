package com.example.pomodoroapp.ui.screen

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.pomodoroapp.ui.viewmodel.StatsRange
import com.example.pomodoroapp.ui.viewmodel.TaskViewModel
import java.time.LocalDate

@Composable
fun StatsScreen(vm: TaskViewModel) {
    val stats by vm.stats.collectAsState()
    val range by vm.statsRange.collectAsState()
    val dateItems = remember { (0..29).map { LocalDate.now().minusDays(it.toLong()) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row {
            FilterChip(
                selected = range == StatsRange.WEEK,
                onClick = { vm.statsRange.value = StatsRange.WEEK },
                label = { Text("Weekly") }
            )
            Spacer(Modifier.width(8.dp))
            FilterChip(
                selected = range == StatsRange.MONTH,
                onClick = { vm.statsRange.value = StatsRange.MONTH },
                label = { Text("Monthly") }
            )
        }

        Spacer(Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(dateItems) { day ->
                AssistChip(
                    onClick = { vm.selectedDate.value = day },
                    label = { Text("${day.monthValue}/${day.dayOfMonth}") }
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        DonutChart(completed = stats.completed, pending = stats.pending)

        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            MiniProgress(label = "Focus", value = stats.focusRate)
            MiniProgress(label = "Done", value = stats.completionRate)
            MiniProgress(label = "Consistency", value = stats.consistencyRate)
        }
    }
}

@Composable
private fun DonutChart(completed: Int, pending: Int) {
    val total = (completed + pending).coerceAtLeast(1)
    val completedSweep = 360f * completed / total.toFloat()

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = Color(0xFFE8F5EE),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 40f, cap = StrokeCap.Round),
                size = Size(size.width, size.height)
            )
            drawArc(
                color = Emerald,
                startAngle = -90f,
                sweepAngle = completedSweep,
                useCenter = false,
                style = Stroke(width = 40f, cap = StrokeCap.Round),
                size = Size(size.width, size.height)
            )
        }
        Text(text = "${completed * 100 / total}%", style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
private fun MiniProgress(label: String, value: Float) {
    val v = value.coerceIn(0f, 1f)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color(0xFFEAEAEA),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 10f)
                )
                drawArc(
                    color = Emerald,
                    startAngle = -90f,
                    sweepAngle = 360f * v,
                    useCenter = false,
                    style = Stroke(width = 10f)
                )
            }
            Text("${(v * 100).toInt()}%")
        }
        Text(label)
    }
}

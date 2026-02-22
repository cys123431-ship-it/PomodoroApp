package com.example.pomodoroapp.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.pomodoroapp.ui.viewmodel.TaskViewModel
import java.time.LocalDate

@Composable
fun CalendarScreen(vm: TaskViewModel) {
    val currentMonth by vm.calendarMonth.collectAsState()
    val dots by vm.monthDotDays.collectAsState()
    val selectedDate by vm.selectedDate.collectAsState()
    val tasks by vm.selectedDateTasks.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = vm::prevMonth) { Text("<") }
            Text(
                text = "${currentMonth.year}.${currentMonth.monthValue}",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = vm::nextMonth) { Text(">") }
        }

        CalendarGrid(
            year = currentMonth.year,
            month = currentMonth.monthValue,
            dots = dots,
            selectedDay = selectedDate.dayOfMonth.takeIf {
                selectedDate.year == currentMonth.year && selectedDate.monthValue == currentMonth.monthValue
            },
            onDayClick = { day ->
                vm.selectedDate.value = LocalDate.of(currentMonth.year, currentMonth.monthValue, day)
            }
        )

        Spacer(modifier = Modifier.height(12.dp))
        Text("Tasks for selected date", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tasks, key = { it.id }) { task ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(task.title)
                        Text(task.description)
                    }
                }
            }
        }

        Button(
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Emerald)
        ) {
            Text("EDIT TASK")
        }
    }
}

@Composable
private fun CalendarGrid(
    year: Int,
    month: Int,
    dots: Set<Int>,
    selectedDay: Int?,
    onDayClick: (Int) -> Unit
) {
    val first = LocalDate.of(year, month, 1)
    val lastDay = first.lengthOfMonth()
    val offset = first.dayOfWeek.value % 7
    val totalCells = offset + lastDay
    val rows = (totalCells + 6) / 7

    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                Text(day, modifier = Modifier.width(40.dp))
            }
        }

        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                for (c in 0..6) {
                    val index = r * 7 + c
                    val day = index - offset + 1
                    if (day in 1..lastDay) {
                        Column(
                            modifier = Modifier
                                .width(40.dp)
                                .clickable { onDayClick(day) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = day.toString(),
                                color = if (selectedDay == day) Emerald else MaterialTheme.colorScheme.onBackground
                            )
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .background(
                                        color = if (dots.contains(day)) Emerald else Color.Transparent,
                                        shape = androidx.compose.foundation.shape.CircleShape
                                    )
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(40.dp))
                    }
                }
            }
        }
    }
}

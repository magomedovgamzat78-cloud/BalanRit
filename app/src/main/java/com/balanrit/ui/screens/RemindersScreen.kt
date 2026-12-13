package com.balanrit.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.balanrit.logic.Validation
import com.balanrit.ui.HabitIcons
import com.balanrit.ui.components.BalanRitCard
import com.balanrit.viewmodel.HabitsViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

@Composable
fun RemindersScreen(onEdit: (Long) -> Unit, vm: HabitsViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    var selectedEpoch by rememberSaveable { mutableLongStateOf(LocalDate.now().toEpochDay()) }
    val selected = LocalDate.ofEpochDay(selectedEpoch)
    val habits = state.habits
        .filter { it.hasReminder && it.isActiveOn(selected) }
        .sortedBy { it.timeMinutes }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "РАСПИСАНИЕ",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Text("Напоминания", style = MaterialTheme.typography.headlineSmall)
            }
            IconButton(onClick = { onEdit(0) }) {
                Icon(Icons.Filled.Add, "Добавить привычку", tint = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            (0..6).forEach { offset ->
                val date = monday.plusDays(offset.toLong())
                val active = date.toEpochDay() == selectedEpoch
                Column(
                    Modifier
                        .width(42.dp)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary else Color.Transparent,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { selectedEpoch = date.toEpochDay() }
                        .padding(vertical = 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "${date.dayOfMonth}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        Validation.dayShort(date.dayOfWeek.value).lowercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) {
                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            if (habits.isEmpty()) {
                "На этот день напоминаний нет"
            } else {
                "Уведомления приходят в выбранное время, даже если приложение закрыто."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))

        if (habits.isEmpty()) {
            BalanRitCard {
                Text(
                    "Добавь привычку с напоминанием — и она появится в расписании.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(Modifier.weight(1f)) {
            items(habits, key = { it.id }) { habit ->
                Row(Modifier.fillMaxWidth().height(82.dp)) {
                    Text(
                        Validation.formatTime(habit.timeMinutes),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(48.dp).padding(top = 14.dp)
                    )
                    Box(Modifier.width(22.dp).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                        Box(
                            Modifier
                                .width(2.dp)
                                .fillMaxHeight()
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                        Box(
                            Modifier
                                .padding(top = 16.dp)
                                .size(12.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(99.dp))
                        )
                    }
                    BalanRitCard(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 10.dp)
                            .clickable { onEdit(habit.id) }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                HabitIcons.vector(habit.icon),
                                contentDescription = null,
                                tint = Color(habit.color),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(habit.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    Validation.daysLabel(habit.daysMask),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "›",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = { onEdit(0) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Filled.Add, null)
                    Text("  Добавить привычку")
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

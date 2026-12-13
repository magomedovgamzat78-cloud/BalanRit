package com.balanrit.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.balanrit.data.Habit
import com.balanrit.logic.Health
import com.balanrit.logic.Validation
import com.balanrit.ui.components.Avatar
import com.balanrit.ui.components.BalanRitCard
import com.balanrit.ui.components.HabitRow
import com.balanrit.ui.components.ProgressRing
import com.balanrit.ui.components.SectionTitle
import com.balanrit.ui.components.SkeletonBlock
import com.balanrit.ui.dateLabel
import com.balanrit.ui.greeting
import com.balanrit.viewmodel.TodayViewModel
import java.time.LocalTime
import kotlinx.coroutines.delay

@Composable
fun TodayScreen(
    onEditHabit: (Long) -> Unit,
    onReminders: () -> Unit,
    onAllHabits: () -> Unit,
    vm: TodayViewModel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val animatedDone by animateIntAsState(
        targetValue = state.daysDone,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "done"
    )
    val animatedPercent by animateIntAsState(
        targetValue = state.percent,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "percent"
    )
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }

    var showSkeleton by remember { mutableStateOf(false) }
    LaunchedEffect(state.loading) {
        if (state.loading) {
            delay(120)
            if (state.loading) showSkeleton = true
        } else {
            showSkeleton = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(
                        dateLabel(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "${greeting()}, ${state.name.ifBlank { "друг" }}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                IconButton(onClick = onReminders) {
                    Icon(Icons.Filled.Notifications, "Напоминания", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Avatar(name = state.name, path = state.avatar, size = 42.dp)
            }

            Spacer(Modifier.height(16.dp))

            BalanRitCard(background = MaterialTheme.colorScheme.surface) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(state.percent) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "$animatedDone",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "из ${state.habits.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text("День идёт по плану", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Выполнено $animatedPercent% привычек",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Tag("${state.streak} дн. подряд", icon = Icons.Filled.LocalFireDepartment, warm = true)
                            val next = nextReminder(state.habits)
                            if (next != null) Tag(Validation.formatTime(next.timeMinutes), icon = com.balanrit.ui.HabitIcons.vector(next.icon))
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            WaterCard(
                drunk = state.water,
                goal = state.goal,
                percent = Health.waterPercent(state.water, state.goal),
                onAdd = { vm.addWater(250) },
                onRemove = { vm.addWater(-250) }
            )

            Spacer(Modifier.height(10.dp))
            BalanRitCard {
                SectionTitle("Привычки", "Все", onAllHabits)
                if (state.habits.isEmpty()) {
                    Text(
                        "Пока нет привычек. Добавь первую — и начни с маленького шага.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                state.habits.forEach { habit ->
                    HabitRow(
                        habit = habit,
                        done = habit.id in state.done,
                        onToggle = { vm.toggle(habit.id) },
                        onEdit = { onEditHabit(habit.id) }
                    )
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onEditHabit(0) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(26.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Filled.Add, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp)) }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Добавить привычку",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            nextReminder(state.habits)?.let { habit ->
                Spacer(Modifier.height(10.dp))
                BalanRitCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                Validation.formatTime(habit.timeMinutes),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Следующее: ${habit.name}", style = MaterialTheme.typography.titleSmall)
                            Text(
                                Validation.daysLabel(habit.daysMask),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            com.balanrit.ui.HabitIcons.vector(habit.icon),
                            contentDescription = null,
                            tint = Color(habit.color),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        AnimatedVisibility(
            visible = showSkeleton,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(220))
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                SkeletonBlock(Modifier.width(160.dp).height(14.dp))
                Spacer(Modifier.height(10.dp))
                SkeletonBlock(Modifier.width(260.dp).height(30.dp))
                Spacer(Modifier.height(22.dp))
                SkeletonBlock(Modifier.fillMaxWidth().height(132.dp))
                Spacer(Modifier.height(12.dp))
                SkeletonBlock(Modifier.fillMaxWidth().height(188.dp))
                Spacer(Modifier.height(12.dp))
                SkeletonBlock(Modifier.fillMaxWidth().height(240.dp))
            }
        }
    }
}

@Composable
private fun Tag(text: String, icon: ImageVector? = null, warm: Boolean = false) {
    val bg = if (warm) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer
    val fg = if (warm) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer
    Row(
        Modifier.background(bg, RoundedCornerShape(99.dp)).padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(text, style = MaterialTheme.typography.labelSmall, color = fg)
    }
}

@Composable
private fun WaterCard(drunk: Int, goal: Int, percent: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    BalanRitCard {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    "ВОДА",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        Validation.formatLiters(drunk),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        " / ${Validation.formatLiters(goal)} л",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
            Box(
                Modifier.background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(99.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    "$percent% нормы",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        val glasses = (goal + 249) / 250
        val fill by animateFloatAsState(
            targetValue = drunk.toFloat() / 250f,
            animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
            label = "glasses"
        )
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(glasses.coerceAtMost(10)) { index ->
                val filled = index + 1 <= fill
                Box(
                    Modifier
                        .weight(1f)
                        .height(28.dp)
                        .background(
                            if (filled) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
                            },
                            RoundedCornerShape(6.dp)
                        )
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        val animatedFill by animateFloatAsState(
            targetValue = percent.coerceIn(0, 100) / 100f,
            animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
            label = "waterBar"
        )
        Box(
            Modifier.fillMaxWidth().height(7.dp)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.13f), RoundedCornerShape(99.dp))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(animatedFill)
                    .height(7.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(99.dp))
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (drunk >= goal) "Норма выполнена" else "Осталось ${Validation.formatLiters(goal - drunk)} л · норма по весу",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = onRemove,
                shape = RoundedCornerShape(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp),
                modifier = Modifier.height(38.dp)
            ) { Text("−250", style = MaterialTheme.typography.labelLarge) }
            Spacer(Modifier.width(6.dp))
            Button(
                onClick = onAdd,
                shape = RoundedCornerShape(12.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                modifier = Modifier.height(38.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) { Text("+ Стакан", style = MaterialTheme.typography.labelLarge) }
        }
    }
}

private fun nextReminder(habits: List<Habit>): Habit? {
    val now = LocalTime.now()
    val minutes = now.hour * 60 + now.minute
    return habits.filter { it.timeMinutes != null }
        .sortedBy { it.timeMinutes }
        .let { list -> list.firstOrNull { (it.timeMinutes ?: 0) >= minutes } ?: list.firstOrNull() }
}

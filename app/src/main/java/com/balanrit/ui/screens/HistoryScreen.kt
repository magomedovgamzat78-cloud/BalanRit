package com.balanrit.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.balanrit.logic.Validation
import com.balanrit.ui.components.BalanRitCard
import com.balanrit.ui.monthLabel
import com.balanrit.viewmodel.HistoryViewModel
import java.time.LocalDate

@Composable
fun HistoryScreen(onBack: () -> Unit, vm: HistoryViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.load(state.month) }
    val month = state.month
    val first = month.atDay(1)
    val offset = first.dayOfWeek.value - 1
    val cells: List<LocalDate?> = List(offset) { null } +
        (1..month.lengthOfMonth()).map { month.atDay(it) }
    val rows = cells.chunked(7)

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Назад") }
            Text("История", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            MonthArrow("‹") { vm.previous() }
            Text(
                monthLabel(first),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            MonthArrow("›") { vm.next() }
        }
        Spacer(Modifier.height(6.dp))

        BalanRitCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEach {
                    Text(
                        it,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            val byDate = state.days.associateBy { it.date }
            rows.forEach { week ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    repeat(7) { index ->
                        val date = week.getOrNull(index)
                        val stat = date?.let { byDate[it] }
                        Box(
                            Modifier
                                .weight(1f)
                                .padding(2.dp)
                                .height(38.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    when {
                                        date == null -> Color.Transparent
                                        date == LocalDate.now() -> MaterialTheme.colorScheme.primaryContainer
                                        stat == null || stat.total == 0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                        stat.percent >= 75 -> MaterialTheme.colorScheme.primary
                                        stat.percent >= 40 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                        stat.percent > 0 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (date == LocalDate.now()) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    RoundedCornerShape(9.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (date != null) {
                                Text(
                                    "${date.dayOfMonth}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (stat != null && stat.percent >= 75) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    fontWeight = if (date == LocalDate.now()) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        BalanRitCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${state.percent}%",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.size(12.dp))
                Column {
                    Text("Выполнение за месяц", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${state.done} из ${state.planned} запланированных привычек",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                LegendBox(MaterialTheme.colorScheme.primary, "75%+")
                LegendBox(MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), "40–74%")
                LegendBox(MaterialTheme.colorScheme.primary.copy(alpha = 0.28f), "1–39%")
                LegendBox(MaterialTheme.colorScheme.surfaceVariant, "0%")
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MonthArrow(text: String, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) {
        Text(text, style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
private fun LegendBox(color: Color, label: String) {
    Box(Modifier.size(12.dp).background(color, RoundedCornerShape(4.dp)))
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

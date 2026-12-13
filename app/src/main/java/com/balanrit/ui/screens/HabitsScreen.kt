package com.balanrit.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.balanrit.ui.components.BalanRitCard
import com.balanrit.ui.components.HabitRow
import com.balanrit.viewmodel.HabitsViewModel

@Composable
fun HabitsScreen(onEditHabit: (Long) -> Unit, vm: HabitsViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "ВСЕГО ${state.habits.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Text("Привычки", style = MaterialTheme.typography.headlineSmall)
            }
            Button(
                onClick = { onEditHabit(0) },
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp)
            ) {
                Icon(Icons.Filled.Add, null, Modifier.height(18.dp))
                Text(" Добавить")
            }
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = state.query,
            onValueChange = vm::search,
            placeholder = { Text("Поиск по названию") },
            leadingIcon = { Icon(Icons.Filled.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.filter == HabitsViewModel.Filter.ALL,
                onClick = { vm.filter(HabitsViewModel.Filter.ALL) },
                label = { Text("Все") },
                colors = chipColors()
            )
            FilterChip(
                selected = state.filter == HabitsViewModel.Filter.WITH_REMINDER,
                onClick = { vm.filter(HabitsViewModel.Filter.WITH_REMINDER) },
                label = { Text("С напоминанием") },
                colors = chipColors()
            )
        }
        Spacer(Modifier.height(10.dp))
        if (state.visible.isEmpty()) {
            BalanRitCard {
                Text(
                    if (state.query.isBlank()) {
                        "Здесь пока пусто. Добавь привычку — это займёт полминуты."
                    } else {
                        "Ничего не нашлось по запросу «${state.query}»."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 16.dp)) {
            items(state.visible, key = { it.id }) { habit ->
                BalanRitCard {
                    HabitRow(
                        habit = habit,
                        done = habit.id in state.done,
                        onToggle = { vm.toggle(habit.id) },
                        onEdit = { onEditHabit(habit.id) }
                    )
                }
            }
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Нажми на привычку, чтобы отметить её на сегодня. «⋯» — редактирование.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
)

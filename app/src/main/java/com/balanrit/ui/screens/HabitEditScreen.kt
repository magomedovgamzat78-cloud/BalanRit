package com.balanrit.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.balanrit.logic.Validation
import com.balanrit.ui.components.BalanRitCard
import com.balanrit.ui.components.SectionTitle
import com.balanrit.viewmodel.HabitEditViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitEditScreen(habitId: Long, onBack: () -> Unit, vm: HabitEditViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    var showTime by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(habitId) { vm.load(habitId) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Назад") }
            Text(
                if (state.id == 0L) "Новая привычка" else "Редактирование",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.weight(1f))
            if (state.id != 0L) {
                IconButton(onClick = { confirmDelete = true }) {
                    Icon(Icons.Filled.Delete, "Удалить", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = state.name,
            onValueChange = { value -> vm.edit { it.copy(name = value.take(60)) } },
            label = { Text("Название") },
            placeholder = { Text("Например, растяжка 10 минут") },
            singleLine = true,
            isError = state.error != null,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        state.error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        SectionTitle("Иконка")
        HabitEditViewModel.icons.chunked(7).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                row.forEach { icon ->
                    val selected = com.balanrit.ui.HabitIcons.keyOf(state.icon) == icon
                    Box(
                        Modifier
                            .size(44.dp)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                RoundedCornerShape(13.dp)
                            )
                            .border(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(13.dp)
                            )
                            .clickable { vm.edit { it.copy(icon = icon) } },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            com.balanrit.ui.HabitIcons.vector(icon),
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        SectionTitle("Цвет")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HabitEditViewModel.colors.forEach { color ->
                Box(
                    Modifier
                        .size(34.dp)
                        .background(Color(color), CircleShape)
                        .border(
                            if (color == state.color) 3.dp else 0.dp,
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                            CircleShape
                        )
                        .clickable { vm.edit { it.copy(color = color) } }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        SectionTitle("Напоминание")
        BalanRitCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Присылать уведомление", style = MaterialTheme.typography.titleSmall)
                    Text(
                        if (state.time == null) {
                            "Без напоминания"
                        } else {
                            "Каждый выбранный день в ${Validation.formatTime(state.time)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = state.time != null,
                    onCheckedChange = { on ->
                        vm.edit { it.copy(time = if (on) 9 * 60 else null) }
                    }
                )
            }
            if (state.time != null) {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { showTime = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Время: ${Validation.formatTime(state.time)}")
                }
            }
        }

        SectionTitle("Дни недели")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..7).forEach { day ->
                val selected = state.mask and (1 shl (day - 1)) != 0
                Box(
                    Modifier
                        .weight(1f)
                        .height(46.dp)
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            RoundedCornerShape(12.dp)
                        )
                        .border(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { vm.toggleDay(day - 1) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        Validation.dayShort(day),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            Validation.daysLabel(state.mask),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(22.dp))
        Button(
            onClick = { vm.save(onBack) },
            enabled = !state.saving,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(15.dp)
        ) { Text("Сохранить", style = MaterialTheme.typography.titleMedium) }
        Spacer(Modifier.height(24.dp))
    }

    if (showTime) {
        val st = rememberTimePickerState(
            initialHour = (state.time ?: 480) / 60,
            initialMinute = (state.time ?: 480) % 60,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = {
                    vm.edit { it.copy(time = st.hour * 60 + st.minute) }
                    showTime = false
                }) { Text("Готово") }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text("Отмена") } },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    TimePicker(state = st)
                }
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Удалить привычку?") },
            text = { Text("История отметок тоже удалится. Это действие нельзя отменить.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    vm.delete(onBack)
                }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Отмена") } }
        )
    }
}

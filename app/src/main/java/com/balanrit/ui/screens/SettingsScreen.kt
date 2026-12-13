package com.balanrit.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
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
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.balanrit.logic.Health
import com.balanrit.logic.Validation
import com.balanrit.ui.components.Avatar
import com.balanrit.ui.components.BalanRitCard
import com.balanrit.viewmodel.SettingsViewModel
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SettingsScreen(
    onProfile: () -> Unit,
    onThemeChanged: (Int) -> Unit,
    vm: SettingsViewModel = viewModel(),
    sharedScope: AnimatedVisibilityScope? = null,
    sharedTransitionScope: SharedTransitionScope? = null
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val avatarModifier = if (sharedScope != null && sharedTransitionScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(rememberSharedContentState("profile-avatar"), sharedScope)
        }
    } else {
        Modifier
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var snack by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Text("ПРОФИЛЬ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Настройки", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        BalanRitCard(modifier = Modifier.clickable(onClick = onProfile)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(name = state.name, path = state.avatar, size = 52.dp, modifier = avatarModifier)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(state.name.ifBlank { "Друг" }, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Профиль здоровья · ${Validation.formatLiters(state.norm)} л в день",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text("›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 22.sp)
            }
        }

        Spacer(Modifier.height(10.dp))
        BalanRitCard {
            Text("Норма воды", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(2.dp))
            Text(
                "${Validation.formatLiters(state.goal)} л в день · ${state.weight} кг",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("0,5", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(
                    value = state.goal.toFloat(),
                    onValueChange = { vm.setGoal((it / 50).roundToInt() * 50) },
                    valueRange = 500f..4000f,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
                Text("4 л", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "По весу: ${Validation.formatLiters(Health.waterNormMl(state.weight))} л",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = vm::goalByWeight) { Text("Рассчитать") }
            }
        }

        Spacer(Modifier.height(10.dp))
        BalanRitCard {
            Text("Тема", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1 to "Светлая", 2 to "Тёмная", 0 to "Системная").forEach { (value, label) ->
                    FilterChip(
                        selected = state.theme == value,
                        onClick = {
                            vm.setTheme(value)
                            onThemeChanged(value)
                        },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        BalanRitCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Напоминания", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Уведомления о привычках и воде",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = state.notifications, onCheckedChange = {
                    vm.setNotifications(it)
                    vm.rescheduleAll()
                })
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Звук и вибрация", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Тихий режим — только беззвучные уведомления",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = state.vibration, onCheckedChange = vm::setVibration)
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Проверить уведомление", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Покажет тестовое напоминание сразу",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = { vm.testNotification(context) }) { Text("Показать") }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Тихие часы", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${Validation.formatTime(state.quietStart)}–${Validation.formatTime(state.quietEnd)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = state.quiet, onCheckedChange = vm::setQuiet)
            }
        }

        if (!state.exactAlarms) {
            Spacer(Modifier.height(10.dp))
            BalanRitCard(background = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    "Точные напоминания ограничены системой",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    "Разреши «Будильники и напоминания», чтобы уведомления приходили минута в минуту.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(
                                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Разрешить") }
            }
        }

        Spacer(Modifier.height(10.dp))
        BalanRitCard {
            Text("Данные", style = MaterialTheme.typography.titleSmall)
            Text(
                "Резервная копия привычек, отметок и воды в CSV",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    scope.launch {
                        val file = vm.export()
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/csv"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(share, "Экспорт BalanRit"))
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Экспортировать CSV") }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "BalanRit 1.0 · локальные данные, без облака\nНапоминания работают офлайн",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(28.dp))
    }
}

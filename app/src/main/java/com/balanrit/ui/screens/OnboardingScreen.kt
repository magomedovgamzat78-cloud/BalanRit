package com.balanrit.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.balanrit.R
import com.balanrit.logic.Health
import com.balanrit.logic.Validation
import com.balanrit.viewmodel.OnboardingViewModel

@Composable
fun OnboardingScreen(onDone: () -> Unit, vm: OnboardingViewModel = viewModel()) {
    val state by vm.state.collectAsState()

    Column(
        Modifier.fillMaxSize().padding(horizontal = 24.dp).padding(top = 24.dp, bottom = 20.dp)
    ) {
        Row(Modifier.fillMaxWidth().height(44.dp), verticalAlignment = Alignment.CenterVertically) {
            if (state.step > 0) {
                IconButton(onClick = vm::back) { Icon(Icons.Filled.ArrowBack, "Назад") }
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { index ->
                    Box(
                        Modifier
                            .width(if (index == state.step) 22.dp else 8.dp)
                            .height(8.dp)
                            .background(
                                if (index <= state.step) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                },
                                RoundedCornerShape(99.dp)
                            )
                    )
                }
            }
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(28.dp))
            AnimatedContent(
                targetState = state.step,
                transitionSpec = {
                    // Enter/Exit: fade + scale inside the screen, no spatial shift.
                    (
                        fadeIn(tween(220, easing = androidx.compose.animation.core.LinearOutSlowInEasing)) +
                            scaleIn(
                                tween(220, easing = androidx.compose.animation.core.LinearOutSlowInEasing),
                                initialScale = 0.8f
                            )
                        ) togetherWith
                        (
                            fadeOut(tween(90, easing = androidx.compose.animation.core.FastOutLinearInEasing)) +
                                scaleOut(
                                    tween(90, easing = androidx.compose.animation.core.FastOutLinearInEasing),
                                    targetScale = 0.96f
                                )
                            )
                },
                modifier = Modifier.fillMaxWidth(),
                label = "onboarding-step"
            ) { step ->
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    when (step) {
                        0 -> IntroPage()
                        1 -> FeaturesPage()
                        else -> AboutYouPage(state, vm::setName, vm::setWeight)
                    }
                }
            }
        }

        Button(
            onClick = { if (state.step < 2) vm.next() else vm.finish(onDone) },
            enabled = !state.saving,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(
                if (state.step < 2) "Далее" else "Начать",
                style = MaterialTheme.typography.titleMedium
            )
        }
        if (state.error != null) {
            Text(
                state.error!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun IntroPage() {
    Box(
        Modifier.size(148.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.size(148.dp)
        )
    }
    Spacer(Modifier.height(28.dp))
    Text(
        "Привычки, которые держатся",
        style = MaterialTheme.typography.headlineMedium,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(12.dp))
    Text(
        "«BalanRit» помогает отмечать маленькие шаги каждый день: зарядка, вода, витамины и всё, что важно именно тебе.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
}

@Composable
private fun FeaturesPage() {
    Text("Всё в одном месте", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
    Spacer(Modifier.height(24.dp))
    Feature(Icons.Filled.WaterDrop, "Вода по норме", "Норма считается по весу: 30 мл на килограмм")
    Feature(Icons.Filled.NotificationsActive, "Настоящие напоминания", "Придут даже при закрытом приложении")
    Feature(Icons.Filled.BarChart, "Статистика и серии", "Процент выполнения, графики и история по дням")
    Feature(Icons.Filled.DarkMode, "Тёмная тема", "Комфортно вечером и утром")
}

@Composable
private fun Feature(icon: ImageVector, title: String, text: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(52.dp).background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AboutYouPage(state: OnboardingViewModel.UiState, setName: (String) -> Unit, setWeight: (Int) -> Unit) {
    Text("Давай познакомимся", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
    Spacer(Modifier.height(8.dp))
    Text(
        "Имя нужно для приветствия, вес — чтобы посчитать норму воды.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(24.dp))
    OutlinedTextField(
        value = state.name,
        onValueChange = setName,
        label = { Text("Как тебя зовут?") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(14.dp))
    OutlinedTextField(
        value = state.weight.toString(),
        onValueChange = { text -> text.filter(Char::isDigit).take(3).toIntOrNull()?.let(setWeight) },
        label = { Text("Вес, кг") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(Modifier.height(20.dp))
    Column(
        Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(20.dp)).padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Твоя норма воды", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
        Spacer(Modifier.height(4.dp))
        Text(
            "${Validation.formatLiters(state.goal)} л в день",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "30 мл × ${state.weight} кг",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
    }
}

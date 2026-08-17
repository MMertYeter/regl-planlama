package com.mert.reglplanlama.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IconButton
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mert.reglplanlama.ui.home.components.CycleRingChart
import com.mert.reglplanlama.ui.theme.AccentButton
import com.mert.reglplanlama.ui.theme.CreamBackground
import com.mert.reglplanlama.ui.theme.TextSecondary

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onFinished: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isComplete) {
        if (uiState.isComplete) onFinished()
    }

    Scaffold(containerColor = CreamBackground) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (uiState.step) {
                1 -> StepCycleLength(
                    value = uiState.cycleLengthDays,
                    onChange = viewModel::onCycleLengthChanged,
                    onNext = viewModel::onNextFromCycleLength
                )
                2 -> StepBleedingDuration(
                    value = uiState.bleedingDurationDays,
                    onChange = viewModel::onBleedingDurationChanged,
                    onNext = viewModel::onNextFromBleeding,
                    onBack = viewModel::onBack
                )
                3 -> StepPreview(
                    uiState = uiState,
                    onConfirm = viewModel::onConfirm,
                    onBack = viewModel::onBack
                )
            }
        }
    }
}

@Composable
private fun StepCycleLength(value: Int, onChange: (Int) -> Unit, onNext: () -> Unit) {
    Text("Kaç günde bir regl oluyorsun?", style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(24.dp))
    NumberStepper(value = value, range = 15..60, onChange = onChange)
    Spacer(Modifier.height(32.dp))
    Button(
        onClick = onNext,
        colors = ButtonDefaults.buttonColors(containerColor = AccentButton),
        modifier = Modifier.fillMaxWidth()
    ) { Text("Devam Et") }
}

@Composable
private fun StepBleedingDuration(value: Int, onChange: (Int) -> Unit, onNext: () -> Unit, onBack: () -> Unit) {
    Text("Kanama kaç gün sürüyor?", style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(24.dp))
    NumberStepper(value = value, range = 1..15, onChange = onChange)
    Spacer(Modifier.height(32.dp))
    Button(
        onClick = onNext,
        colors = ButtonDefaults.buttonColors(containerColor = AccentButton),
        modifier = Modifier.fillMaxWidth()
    ) { Text("Devam Et") }
    TextButton(onClick = onBack) { Text("Geri") }
}

@Composable
private fun StepPreview(uiState: OnboardingUiState, onConfirm: () -> Unit, onBack: () -> Unit) {
    Text("Döngün böyle görünecek", style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(24.dp))
    CycleRingChart(
        segments = uiState.previewSegments,
        currentDay = 1,
        modifier = Modifier.fillMaxWidth()
    )
    uiState.validationMessage?.let {
        Spacer(Modifier.height(12.dp))
        Text(it, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
    Spacer(Modifier.height(32.dp))
    Button(
        onClick = onConfirm,
        colors = ButtonDefaults.buttonColors(containerColor = AccentButton),
        modifier = Modifier.fillMaxWidth()
    ) { Text("Onayla ve Başla") }
    TextButton(onClick = onBack) { Text("Geri") }
}

@Composable
private fun NumberStepper(value: Int, range: IntRange, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        IconButton(onClick = { if (value - 1 >= range.first) onChange(value - 1) }) {
            Icon(Icons.Filled.Remove, contentDescription = "Azalt")
        }
        Text(
            text = "$value gün",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        IconButton(onClick = { if (value + 1 <= range.last) onChange(value + 1) }) {
            Icon(Icons.Filled.Add, contentDescription = "Artır")
        }
    }
}

package com.mert.reglplanlama.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToCalendar: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToOnboarding: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(containerColor = CreamBackground) { padding ->
        androidx.compose.runtime.LaunchedEffect(uiState.isLoading, uiState.settings) {
            if (!uiState.isLoading && uiState.settings == null) {
                onNavigateToOnboarding()
            }
        }

        when {
            uiState.isLoading -> LoadingState(padding)
            uiState.settings == null -> LoadingState(padding) // onboarding'e yönlendirilirken kısa bekleme ekranı
            else -> HomeContent(
                uiState = uiState,
                padding = padding,
                onStartTodayClicked = viewModel::onStartTodayClicked,
                onDismissDialog = viewModel::onDismissStartDialog,
                onConfirmStart = viewModel::onConfirmStartToday,
                onNavigateToCalendar = onNavigateToCalendar,
                onNavigateToSettings = onNavigateToSettings
            )
        }
    }
}

@Composable
private fun LoadingState(padding: PaddingValues) {
    Box(
        modifier = Modifier.fillMaxSize().padding(padding),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = AccentButton)
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    padding: PaddingValues,
    onStartTodayClicked: () -> Unit,
    onDismissDialog: () -> Unit,
    onConfirmStart: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Regl Planlama",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        CycleRingChart(
            segments = uiState.segments,
            currentDay = uiState.currentDay,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Text(
            text = "Bu tahminler ortalama döngü istatistiklerine dayanır, düzensiz döngülerde sapabilir.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(top = 24.dp, bottom = 16.dp)
        )

        AnimatedVisibility(visible = true) {
            Button(
                onClick = onStartTodayClicked,
                colors = ButtonDefaults.buttonColors(containerColor = AccentButton),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
            ) {
                Text(if (uiState.isNearingPeriod) "Bugün başladı mı?" else "Regl bugün mü başladı?")
            }
        }

        TextButton(onClick = onNavigateToCalendar) {
            Text("Takvimi Gör")
        }
        TextButton(onClick = onNavigateToSettings) {
            Text("Ayarlar")
        }
    }

    if (uiState.showStartConfirmDialog) {
        AlertDialog(
            onDismissRequest = onDismissDialog,
            title = { Text("Yeni döngü") },
            text = { Text("Yeni döngü bugün mü başlıyor?") },
            confirmButton = {
                TextButton(onClick = onConfirmStart) { Text("Evet, başladı") }
            },
            dismissButton = {
                TextButton(onClick = onDismissDialog) { Text("Vazgeç") }
            }
        )
    }
}

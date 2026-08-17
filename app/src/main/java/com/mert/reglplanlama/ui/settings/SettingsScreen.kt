package com.mert.reglplanlama.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IconButton
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mert.reglplanlama.ui.theme.AccentButton
import com.mert.reglplanlama.ui.theme.CreamBackground
import com.mert.reglplanlama.ui.theme.SurfaceCard
import com.mert.reglplanlama.ui.theme.TextPrimary
import com.mert.reglplanlama.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onNavigateToUserLog: () -> Unit,
    onNavigateToTechnicalLog: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScopeCompat()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            scope.launch { snackbarHostState.showSnackbar("Ayarlar kaydedildi") }
        }
    }

    Scaffold(
        containerColor = CreamBackground,
        topBar = {
            TopAppBar(
                title = { Text("Ayarlar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) { Snackbar(it) } }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Döngü Ayarları", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(12.dp))

            SettingsStepperRow(
                label = "Döngü uzunluğu",
                value = uiState.cycleLengthDays,
                unit = "gün",
                range = 15..60,
                onChange = viewModel::onCycleLengthChanged
            )
            Spacer(Modifier.height(8.dp))
            SettingsStepperRow(
                label = "Kanama süresi",
                value = uiState.bleedingDurationDays,
                unit = "gün",
                range = 1..15,
                onChange = viewModel::onBleedingDurationChanged
            )

            uiState.validationMessage?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = viewModel::onSave,
                colors = ButtonDefaults.buttonColors(containerColor = AccentButton),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Kaydet") }

            Spacer(Modifier.height(32.dp))
            Text("Günlükler", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(12.dp))
            SettingsNavRow(title = "Kullanıcı Günlüğü", onClick = onNavigateToUserLog)
            Spacer(Modifier.height(8.dp))
            SettingsNavRow(title = "Teknik Günlük", onClick = onNavigateToTechnicalLog)

            Spacer(Modifier.height(32.dp))
            Text("Yedekleme", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(Modifier.height(12.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceCard.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { /* Bu özellik yakında eklenecek */ }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CloudQueue, contentDescription = null, tint = TextSecondary)
                        Spacer(Modifier.width(12.dp))
                        Text("Bulut Yedekleme (Yakında)", color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsStepperRow(label: String, value: Int, unit: String, range: IntRange, onChange: (Int) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = TextPrimary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (value - 1 >= range.first) onChange(value - 1) }) {
                    Icon(Icons.Filled.Remove, contentDescription = "Azalt")
                }
                Text("$value $unit", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                IconButton(onClick = { if (value + 1 <= range.last) onChange(value + 1) }) {
                    Icon(Icons.Filled.Add, contentDescription = "Artır")
                }
            }
        }
    }
}

@Composable
private fun SettingsNavRow(title: String, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = TextPrimary)
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = TextSecondary)
        }
    }
}

@Composable
private fun rememberCoroutineScopeCompat() = androidx.compose.runtime.rememberCoroutineScope()

package com.mert.reglplanlama.ui.calendar

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IconButton
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mert.reglplanlama.ui.theme.CreamBackground
import com.mert.reglplanlama.ui.theme.SurfaceCard
import com.mert.reglplanlama.ui.theme.TextPrimary
import com.mert.reglplanlama.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = CreamBackground,
        topBar = {
            TopAppBar(
                title = { Text("Takvim") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            SummaryCards(uiState)
            Spacer(Modifier.height(16.dp))
            MonthHeader(
                visibleMonth = uiState.visibleMonth,
                onPrevious = { viewModel.onMonthChanged(-1) },
                onNext = { viewModel.onMonthChanged(1) }
            )
            Spacer(Modifier.height(8.dp))
            CalendarGrid(
                visibleMonth = uiState.visibleMonth,
                selectedDate = uiState.selectedDate,
                onDateSelected = viewModel::onDateSelected,
                phaseColorForDate = { date -> viewModel.phaseForDate(date)?.color }
            )
            Spacer(Modifier.height(16.dp))
            AnimatedContent(targetState = uiState.selectedDate, label = "selectedDayCard") { selected ->
                val phase = viewModel.phaseForDate(selected)
                if (phase != null) {
                    SelectedDayCard(date = selected, phaseName = phase.simpleName, medicalName = phase.medicalName)
                }
            }
        }
    }
}

@Composable
private fun SummaryCards(uiState: CalendarUiState) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Önceki Adet", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(
                    uiState.previousPeriodStart?.let { formatDate(it) } ?: "Henüz yok",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
            }
        }
        Card(
            modifier = Modifier.weight(1f),
            colors = CardDefaults.cardColors(containerColor = SurfaceCard),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Sonraki Adet (Tahmini)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(
                    uiState.nextPeriodEstimate?.let { formatDate(it) } ?: "-",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
                uiState.daysUntilNextPeriod?.let { days ->
                    Text(
                        if (days >= 0) "$days gün kaldı" else "${-days} gün geçti",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(visibleMonth: java.time.YearMonth, onPrevious: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = "Önceki ay")
        }
        Text(
            text = "${visibleMonth.month.getDisplayName(TextStyle.FULL, Locale("tr"))} ${visibleMonth.year}",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        IconButton(onClick = onNext) {
            Icon(Icons.Filled.ChevronRight, contentDescription = "Sonraki ay")
        }
    }
}

@Composable
private fun CalendarGrid(
    visibleMonth: java.time.YearMonth,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    phaseColorForDate: (LocalDate) -> Color?
) {
    val firstDayOfMonth = visibleMonth.atDay(1)
    // Pazartesi=1 ... Pazar=7 -> grid başında kaç boş hücre olacağını hesapla
    val leadingEmptyCells = (firstDayOfMonth.dayOfWeek.value - 1).coerceIn(0, 6)
    val daysInMonth = visibleMonth.lengthOfMonth()

    val dayLabels = listOf("P", "S", "Ç", "P", "C", "C", "P")

    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            dayLabels.forEach {
                Text(it, style = MaterialTheme.typography.labelSmall, color = TextSecondary, textAlign = TextAlign.Center)
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.height(((daysInMonth + leadingEmptyCells) / 7 + 1) * 48.dp)
        ) {
            items(leadingEmptyCells) { Box(Modifier.aspectRatio(1f)) }
            items(daysInMonth) { index ->
                val date = visibleMonth.atDay(index + 1)
                val isSelected = date == selectedDate
                val color = phaseColorForDate(date)
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .padding(2.dp)
                        .clickable { onDateSelected(date) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .background(
                                color = when {
                                    isSelected -> TextPrimary
                                    color != null -> color.copy(alpha = 0.35f)
                                    else -> Color.Transparent
                                },
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            color = if (isSelected) CreamBackground else TextPrimary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDayCard(date: LocalDate, phaseName: String, medicalName: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(formatDate(date), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(phaseName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Text("($medicalName)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
}

private fun formatDate(date: LocalDate): String {
    val month = date.month.getDisplayName(TextStyle.FULL, Locale("tr"))
    return "${date.dayOfMonth} $month ${date.year}"
}

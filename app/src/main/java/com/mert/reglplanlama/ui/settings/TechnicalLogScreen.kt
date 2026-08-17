package com.mert.reglplanlama.ui.settings

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.mert.reglplanlama.logging.clearTechnicalLog
import com.mert.reglplanlama.logging.readTechnicalLog
import com.mert.reglplanlama.ui.theme.CreamBackground
import com.mert.reglplanlama.ui.theme.SurfaceCard
import com.mert.reglplanlama.ui.theme.TextPrimary
import java.io.File

@Composable
fun TechnicalLogScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val logFile = remember { File(context.filesDir, "technical.log") }
    var logContent by remember { mutableStateOf(readTechnicalLog(logFile)) }
    var showClearDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = CreamBackground,
        topBar = {
            TopAppBar(
                title = { Text("Teknik Günlük") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, logContent)
                        }
                        context.startActivity(Intent.createChooser(intent, "Teknik günlüğü paylaş"))
                    }) {
                        Icon(Icons.Filled.Share, contentDescription = "Dışa aktar")
                    }
                    IconButton(onClick = { showClearDialog = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Temizle")
                    }
                }
            )
        }
    ) { padding ->
        SelectionContainer {
            Text(
                text = logContent.ifBlank { "Henüz teknik kayıt yok." },
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(SurfaceCard, RoundedCornerShape(0.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            )
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Teknik günlüğü temizle") },
            text = { Text("technical.log dosyasının tüm içeriği silinecek. Emin misin?") },
            confirmButton = {
                TextButton(onClick = {
                    clearTechnicalLog(logFile)
                    logContent = ""
                    showClearDialog = false
                }) { Text("Sil") }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Vazgeç") }
            }
        )
    }
}

package com.mert.reglplanlama

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mert.reglplanlama.navigation.NavGraph
import com.mert.reglplanlama.ui.theme.ReglPlanlamaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ReglPlanlamaApplication
        val factory = AppViewModelFactory(app.container)

        setContent {
            ReglPlanlamaTheme {
                NavGraph(factory = factory)
            }
        }
    }
}

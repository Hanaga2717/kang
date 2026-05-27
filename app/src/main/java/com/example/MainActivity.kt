package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppDatabase
import com.example.data.repository.PredictionRepository
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.PredictionDetailScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.PredictionViewModel
import com.example.ui.viewmodel.PredictionViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Core Local Room Database & DAO
        val database = AppDatabase.getDatabase(this)
        val predictionDao = database.predictionDao()
        val repository = PredictionRepository(predictionDao)
        
        // Instantiate factory & ViewModel
        val factory = PredictionViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, factory)[PredictionViewModel::class.java]

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val selectedPrediction by viewModel.selectedPrediction.collectAsStateWithLifecycle()

                if (selectedPrediction != null) {
                    PredictionDetailScreen(
                        match = selectedPrediction!!,
                        onBack = { viewModel.selectPrediction(null) }
                    )
                } else {
                    DashboardScreen(
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    androidx.compose.material3.Text(text = "Hello $name!", modifier = modifier)
}

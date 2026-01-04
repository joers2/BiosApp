package com.jinte.biosapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.jinte.biosapp.ui.BiosApp
import com.jinte.biosapp.ui.BiosViewModel
import com.jinte.biosapp.ui.BiosViewModelFactory

/**
 * Dit is de start-Activity van de app (de launcher).
 *
 * Wat gebeurt hier vooral?
 * - We maken een `BiosViewModel` aan (met een `SeatRepository` uit `BiosApplication`).
 * - Daarna starten we de Compose UI via `setContent { ... }`.
 *
 * Ik hou deze Activity expres “licht”: de echte logica zit in de ViewModel.
 */
class MainActivity : ComponentActivity() {
    /** ViewModel die bij deze Activity hoort (zelfde lifecycle). */
    private val viewModel: BiosViewModel by viewModels {
        // Simpele DI: repository halen we uit de Application (lazy singleton).
        BiosViewModelFactory((application as BiosApplication).seatRepository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Start de UI. Compose tekent opnieuw als `uiState` verandert.
            BiosApp(viewModel = viewModel)
        }
    }
}
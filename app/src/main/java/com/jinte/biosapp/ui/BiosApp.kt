package com.jinte.biosapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jinte.biosapp.domain.Seat
import com.jinte.biosapp.ui.theme.BiosTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
/**
 * Dit is het hoofdscherm in Compose.
 *
 * Idee:
 * - UI leest state uit de ViewModel (`collectAsState()`).
 * - Knoppen/inputs roepen functies aan op de ViewModel.
 */
fun BiosApp(viewModel: BiosViewModel) {
    BiosTheme {
        val state by viewModel.uiState.collectAsState()

        Scaffold(
            topBar = { TopAppBar(title = { Text("Bioscoop reservering (demo)") }) },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
            ) {
                Controls(
                    peopleInput = state.peopleInput,
                    message = state.message,
                    onPeopleInputChanged = viewModel::onPeopleInputChanged,
                    onSuggest = viewModel::suggestSeats,
                    onReserve = viewModel::reserveSuggestedSeats,
                    onRandomize = viewModel::randomizeOccupancy,
                    onClear = viewModel::clearAllReservations,
                )

                Spacer(Modifier.height(12.dp))

                Legend()

                Spacer(Modifier.height(12.dp))

                SeatGrid(
                    seats = state.seats,
                    suggestedSeatNumbers = state.suggestedSeatNumbers,
                )
            }
        }
    }
}

@Composable
private fun Controls(
    peopleInput: String,
    message: String?,
    onPeopleInputChanged: (String) -> Unit,
    onSuggest: () -> Unit,
    onReserve: () -> Unit,
    onRandomize: () -> Unit,
    onClear: () -> Unit,
) {
    // Controls houden zelf geen echte state bij.
    // Ze krijgen alles via parameters en sturen events terug via callbacks.
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = peopleInput,
                onValueChange = onPeopleInputChanged,
                label = { Text("Aantal personen") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Button(onClick = onSuggest) { Text("Suggestie") }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onReserve) { Text("Reserveer") }
            Button(onClick = onRandomize, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)) {
                Text("Random bezet")
            }
            Button(onClick = onClear, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)) {
                Text("Alles vrij")
            }
        }

        if (!message.isNullOrBlank()) {
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Legend() {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        LegendItem(color = SeatColors.Free, label = "Vrij")
        LegendItem(color = SeatColors.Occupied, label = "Bezet")
        LegendItem(color = SeatColors.Suggested, label = "Suggestie")
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(color)
                .border(1.dp, MaterialTheme.colorScheme.outline),
        )
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SeatGrid(
    seats: List<Seat>,
    suggestedSeatNumbers: Set<Int>,
) {
    if (seats.isEmpty()) {
        Text("Stoelen laden...", style = MaterialTheme.typography.bodyMedium)
        return
    }

    // Aantal kolommen afleiden uit de data, zodat de grid altijd goed is.
    val cols = (seats.maxOfOrNull { it.colIndex } ?: 0) + 1

    Text(
        "Scherm",
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    )
    Spacer(Modifier.height(6.dp))
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
    )
    Spacer(Modifier.height(12.dp))

    LazyVerticalGrid(
        columns = GridCells.Fixed(cols),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(
            items = seats.sortedBy { it.seatNumber },
            key = { it.seatNumber },
        ) { seat ->
            SeatCell(
                seat = seat,
                isSuggested = suggestedSeatNumbers.contains(seat.seatNumber),
            )
        }
    }
}

@Composable
private fun SeatCell(
    seat: Seat,
    isSuggested: Boolean,
) {
    // Kleurregels (simpel):
    // - bezet = rood (dat wint altijd)
    // - suggestie = blauw
    // - anders = groen (vrij)
    val color = when {
        seat.isOccupied -> SeatColors.Occupied
        isSuggested -> SeatColors.Suggested
        else -> SeatColors.Free
    }

    Box(
        modifier = Modifier
            .size(34.dp)
            .background(color)
            .border(1.dp, MaterialTheme.colorScheme.outline),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = seat.seatNumber.toString(),
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            color = if (seat.isOccupied) Color.White else MaterialTheme.colorScheme.onSurface,
        )
    }
}

private object SeatColors {
    val Free = Color(0xFFB9F6CA)
    val Occupied = Color(0xFFE57373)
    val Suggested = Color(0xFF64B5F6)
}



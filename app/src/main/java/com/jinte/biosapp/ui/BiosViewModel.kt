package com.jinte.biosapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jinte.biosapp.data.SeatRepository
import com.jinte.biosapp.domain.SeatSelector
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel van de app (hier gebeurt het meeste).
 *
 * In het kort:
 * - Houdt bij wat de UI moet tonen (`BiosUiState`).
 * - Vraagt data op/slaat data op via `SeatRepository` (Room).
 * - Roept `SeatSelector` aan om een voorstel voor stoelen te maken.
 *
 * Alles met de database doe ik in `viewModelScope`, zodat het niet op de UI-thread blokkeert.
 */
class BiosViewModel(
    private val seatRepository: SeatRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BiosUiState())
    val uiState: StateFlow<BiosUiState> = _uiState

    init {
        viewModelScope.launch {
            // Opstart-logica (demo):
            // - Als er nog geen stoelen zijn: maak een zaal aan.
            // - Zet een beetje random bezetting zodat je direct iets ziet.
            // - Daarna blijven we de seats “volgen” via een Flow (dus updates komen vanzelf binnen).
            seatRepository.ensureSeats(rows = 12, cols = 20)
            seatRepository.randomizeOccupancy(occupiedFraction = 0.25f)
            seatRepository.observeSeats().collect { seats ->
                _uiState.update { it.copy(seats = seats) }
            }
        }
    }

    /**
     * In de TextField wil ik eigenlijk alleen cijfers.
     * Daarom filter ik hier alles behalve digits weg.
     */
    fun onPeopleInputChanged(value: String) {
        _uiState.update { it.copy(peopleInput = value.filter { ch -> ch.isDigit() }) }
    }

    /**
     * Gebruiker klikt op “Suggestie”.
     * We pakken het aantal personen en laten `SeatSelector` een voorstel maken.
     */
    fun suggestSeats() {
        val people = _uiState.value.peopleInput.toIntOrNull() ?: 0
        if (people <= 0) {
            _uiState.update { it.copy(message = "Vul een geldig aantal personen in.", suggestedSeatNumbers = emptySet(), lastChunks = emptyList()) }
            return
        }

        val selection = SeatSelector.selectSeats(people, _uiState.value.seats)
        if (selection.seatNumbers.isEmpty()) {
            _uiState.update {
                it.copy(
                    message = "Niet genoeg vrije stoelen voor $people personen.",
                    suggestedSeatNumbers = emptySet(),
                    lastChunks = emptyList(),
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                message = buildMessage(people, selection),
                suggestedSeatNumbers = selection.seatNumbers.toSet(),
                lastChunks = selection.chunks,
            )
        }
    }

    /**
     * Gebruiker klikt op “Reserveer”.
     * Dan zetten we de gesuggereerde stoelen op bezet in de database.
     */
    fun reserveSuggestedSeats() {
        val suggested = _uiState.value.suggestedSeatNumbers.toList().sorted()
        if (suggested.isEmpty()) {
            _uiState.update { it.copy(message = "Nog geen suggestie. Klik eerst op 'Suggestie'.") }
            return
        }
        viewModelScope.launch {
            seatRepository.reserveSeats(suggested)
            _uiState.update { it.copy(message = "Gereserveerd: ${suggested.joinToString(", ")}", suggestedSeatNumbers = emptySet(), lastChunks = emptyList()) }
        }
    }

    /** maak opnieuw een willekeurige bezetting in de DB. */
    fun randomizeOccupancy() {
        viewModelScope.launch {
            seatRepository.randomizeOccupancy(occupiedFraction = 0.25f)
            _uiState.update { it.copy(message = "Bezetting opnieuw willekeurig gemaakt.", suggestedSeatNumbers = emptySet(), lastChunks = emptyList()) }
        }
    }

    /** zet alles weer op vrij. */
    fun clearAllReservations() {
        viewModelScope.launch {
            seatRepository.clearAllReservations()
            _uiState.update { it.copy(message = "Alle stoelen zijn weer vrij.", suggestedSeatNumbers = emptySet(), lastChunks = emptyList()) }
        }
    }

    /** Tekst voor de gebruiker: 1 blok = naast elkaar, meerdere blocks = groep gesplitst. */
    private fun buildMessage(people: Int, selection: SeatSelector.Selection): String {
        val chunks = selection.chunks
        return if (chunks.size <= 1) {
            "Groep van $people past naast elkaar: ${selection.seatNumbers.joinToString(", ")}"
        } else {
            val chunkText = chunks.joinToString(" | ") { it.joinToString(", ") }
            "Groep gesplitst in ${chunks.size} blok(ken): $chunkText"
        }
    }
}




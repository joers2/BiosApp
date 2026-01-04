package com.jinte.biosapp.ui

import com.jinte.biosapp.domain.Seat

/**
 * Alles wat de UI nodig heeft om te tekenen.
 */
data class BiosUiState(
    /** Alle stoelen (komt uit Room via de repository). */
    val seats: List<Seat> = emptyList(),

    /** Stoelnummers die we blauw kleuren als suggestie. */
    val suggestedSeatNumbers: Set<Int> = emptySet(),

    /** Als de groep gesplitst is: welke blokken heeft het algoritme gekozen. */
    val lastChunks: List<IntArray> = emptyList(),

    /** Input uit de TextField (String, want de gebruiker typt tekst). */
    val peopleInput: String = "2",

    /** Kleine status/feedback tekst voor de gebruiker. */
    val message: String? = null,
)




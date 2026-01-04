package com.jinte.biosapp.domain

/**
 * “Normale” Seat class die we in de app gebruiken (UI + algoritme).
 *
 * Dit is expres niet de Room entity, zodat we de database-laag los houden van de rest.
 */
data class Seat(
    val seatNumber: Int,
    val rowIndex: Int,
    val colIndex: Int,
    val isOccupied: Boolean,
)




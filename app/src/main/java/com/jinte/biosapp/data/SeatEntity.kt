package com.jinte.biosapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Dit is de Room/SQLite versie van een stoel.
 *
 * - `seatNumber` is de primary key (uniek).
 * - `rowIndex` en `colIndex` zeggen waar de stoel zit in de zaal.
 * - `isOccupied` is of de stoel bezet is.
 */
@Entity(tableName = "seats")
data class SeatEntity(
    @PrimaryKey val seatNumber: Int,
    val rowIndex: Int,
    val colIndex: Int,
    val isOccupied: Boolean,
)




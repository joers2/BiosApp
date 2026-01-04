package com.jinte.biosapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
/**
 * DAO voor `SeatEntity`.
 *
 * Room maakt de echte implementatie voor ons.
 * Handig: `observeAllSeats()` is een Flow, dus de UI krijgt automatisch updates als iets verandert.
 */
interface SeatDao {
    @Query("SELECT * FROM seats ORDER BY seatNumber ASC")
    fun observeAllSeats(): Flow<List<SeatEntity>>

    @Query("SELECT * FROM seats ORDER BY seatNumber ASC")
    suspend fun getAllSeats(): List<SeatEntity>

    @Query("SELECT COUNT(*) FROM seats")
    suspend fun countSeats(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(seats: List<SeatEntity>)

    @Query("UPDATE seats SET isOccupied = 0")
    suspend fun clearOccupied()

    /**
     * Zet meerdere stoelen tegelijk op bezet.
     * `IN (:seatNumbers)` betekent gewoon: “update waar seatNumber in deze lijst zit”.
     */
    @Query("UPDATE seats SET isOccupied = 1 WHERE seatNumber IN (:seatNumbers)")
    suspend fun occupySeats(seatNumbers: List<Int>)
}




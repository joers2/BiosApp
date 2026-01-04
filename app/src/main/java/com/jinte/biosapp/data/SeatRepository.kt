package com.jinte.biosapp.data

import com.jinte.biosapp.domain.Seat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.random.Random

/**
 * Repository voor stoelen.
 *
 * Dit is een soort tussenlaag:
 * - ViewModel hoeft dan niet direct met de DAO/SQL te praten.
 * - Hier zetten we DB calls op de IO thread, zodat de UI niet vastloopt.
 */
class SeatRepository(
    private val seatDao: SeatDao,
) {
    /**
     * Flow met alle stoelen.
     * We mappen `SeatEntity` (DB) naar `Seat` (domain), zodat de UI niet afhankelijk is van Room.
     */
    fun observeSeats(): Flow<List<Seat>> =
        seatDao.observeAllSeats().map { entities -> entities.map { it.toDomain() } }

    /**
     * Als de database nog leeg is, maken we een standaard zaal aan.
     * Stoelnummers tellen we gewoon op van links naar rechts, rij voor rij.
     */
    suspend fun ensureSeats(rows: Int, cols: Int) {
        withContext(Dispatchers.IO) {
            if (seatDao.countSeats() > 0) return@withContext
            val seats = buildList(rows * cols) {
                var seatNumber = 1
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        add(
                            SeatEntity(
                                seatNumber = seatNumber,
                                rowIndex = r,
                                colIndex = c,
                                isOccupied = false,
                            )
                        )
                        seatNumber++
                    }
                }
            }
            seatDao.insertAll(seats)
        }
    }

    /**
     * Demo: zet een percentage van de stoelen random op bezet.
     * Eerst maken we alles vrij, daarna bezetten we een random selectie.
     */
    suspend fun randomizeOccupancy(occupiedFraction: Float) {
        val fraction = occupiedFraction.coerceIn(0f, 1f)
        withContext(Dispatchers.IO) {
            val seats = seatDao.getAllSeats()
            val seatNumbers = seats.map { it.seatNumber }.shuffled(Random(System.currentTimeMillis()))
            val takeCount = (seatNumbers.size * fraction).toInt()
            seatDao.clearOccupied()
            if (takeCount > 0) {
                seatDao.occupySeats(seatNumbers.take(takeCount))
            }
        }
    }

    /** Reserveer: zet de gegeven stoelnummers op bezet. */
    suspend fun reserveSeats(seatNumbers: List<Int>) {
        if (seatNumbers.isEmpty()) return
        withContext(Dispatchers.IO) {
            seatDao.occupySeats(seatNumbers)
        }
    }

    /** Maak alles weer vrij. */
    suspend fun clearAllReservations() {
        withContext(Dispatchers.IO) {
            seatDao.clearOccupied()
        }
    }
}

/** Converteer DB entity naar het domain model dat we in de UI gebruiken. */
private fun SeatEntity.toDomain(): Seat =
    Seat(
        seatNumber = seatNumber,
        rowIndex = rowIndex,
        colIndex = colIndex,
        isOccupied = isOccupied,
    )




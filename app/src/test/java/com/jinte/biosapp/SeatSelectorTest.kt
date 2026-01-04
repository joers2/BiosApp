package com.jinte.biosapp

import com.jinte.biosapp.domain.Seat
import com.jinte.biosapp.domain.SeatSelector
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class SeatSelectorTest {

    @Test
    fun `picks earliest contiguous block`() {
        val seats = buildSeats(rows = 1, cols = 10, occupied = setOf(1, 2, 6))
        val selection = SeatSelector.selectSeats(3, seats)
        assertArrayEquals(intArrayOf(3, 4, 5), selection.seatNumbers)
        assertEquals(1, selection.chunks.size)
    }

    @Test
    fun `splits group when needed`() {
        val seats = buildSeats(rows = 1, cols = 10, occupied = setOf(4, 5, 6, 9))
        // free runs: [1,2,3] and [7,8] and [10]
        val selection = SeatSelector.selectSeats(5, seats)
        assertArrayEquals(intArrayOf(1, 2, 3, 7, 8), selection.seatNumbers)
        assertEquals(2, selection.chunks.size)
    }

    private fun buildSeats(rows: Int, cols: Int, occupied: Set<Int>): List<Seat> {
        val out = ArrayList<Seat>(rows * cols)
        var seatNumber = 1
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                out.add(
                    Seat(
                        seatNumber = seatNumber,
                        rowIndex = r,
                        colIndex = c,
                        isOccupied = occupied.contains(seatNumber),
                    )
                )
                seatNumber++
            }
        }
        return out
    }
}




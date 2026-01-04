package com.jinte.biosapp.domain


/**
 * Stoel-keuze algoritme (zonder database/UI).
 *
 * Wat ik probeer te doen:
 * - Als het kan: iedereen naast elkaar in één rij.
 * - Als dat niet kan: de groep opsplitsen in zo groot mogelijke blokken.
 * - We zoeken van “voor naar achter” (lage rowIndex) en van links naar rechts, dus we pakken de eerste plek die past.
 */
object SeatSelector {
    data class Selection(
        val seatNumbers: IntArray,
        val chunks: List<IntArray>,
    )

    /**
     * Kies stoelen voor `requestedPeople`.
     *
     * Resultaat:
     * - `seatNumbers`: alle gekozen stoelnummers (kan gesplitst zijn)
     * - `chunks`: de blokken die gekozen zijn
     */
    fun selectSeats(
        requestedPeople: Int,
        seats: List<Seat>,
    ): Selection {
        require(requestedPeople > 0) { "requestedPeople must be > 0" }

        // Snelle check: als er in totaal niet genoeg vrije stoelen zijn, hoeven we niet te zoeken.
        val freeCount = seats.count { !it.isOccupied }
        if (freeCount < requestedPeople) {
            return Selection(seatNumbers = intArrayOf(), chunks = emptyList())
        }

        // Groepeer per rij en sorteer links->rechts.
        val seatsByRow: Map<Int, List<Seat>> =
            seats.groupBy { it.rowIndex }.mapValues { (_, rowSeats) -> rowSeats.sortedBy { it.colIndex } }

        // `taken` is een set met seatNumbers die we al gekozen hebben (voor als we moeten splitsen).
        val taken = HashSet<Int>(requestedPeople * 2)
        val chosen = ArrayList<Int>(requestedPeople)
        val chunks = ArrayList<IntArray>()

        var remaining = requestedPeople
        while (remaining > 0) {
            val (block, blockSize) = findBestBlockForRemaining(remaining, seatsByRow, taken)
                ?: break

            val seatNumbers = block.map { it.seatNumber }.toIntArray()
            chunks.add(seatNumbers)
            chosen.addAll(seatNumbers.asList())
            seatNumbers.forEach { taken.add(it) }

            remaining -= blockSize
        }

        return Selection(
            seatNumbers = chosen.toIntArray(),
            chunks = chunks.toList(),
        )
    }

    /**
     * Zoek een blok voor de mensen die nog over zijn.
     * Eerst probeer ik iedereen tegelijk, anders pak ik een iets kleiner blok, enz.
     */
    private fun findBestBlockForRemaining(
        remaining: Int,
        seatsByRow: Map<Int, List<Seat>>,
        taken: Set<Int>,
    ): Pair<List<Seat>, Int>? {
        // Try to fit everybody at once.
        findFirstRunAtLeast(seatsByRow, taken, remaining)?.let { return it to remaining }

        // Otherwise: keep people as much together as possible, but always prefer the earliest seats
        // for the chosen block size.
        for (size in (remaining - 1) downTo 1) {
            findFirstRunAtLeast(seatsByRow, taken, size)?.let { return it to size }
        }
        return null
    }


    /**
     * Vind de eerste aaneengesloten reeks vrije stoelen van lengte `size`.
     *
     * Aaneengesloten = colIndex loopt door zonder “gaten”.
     */
    private fun findFirstRunAtLeast(
        seatsByRow: Map<Int, List<Seat>>,
        taken: Set<Int>,
        size: Int,
    ): List<Seat>? {
        if (size <= 0) return null

        for (rowIndex in seatsByRow.keys.sorted()) {
            val rowSeats = seatsByRow[rowIndex].orEmpty()
            var currentRunStart = 0
            var currentRunLength = 0

            for (i in rowSeats.indices) {
                val s = rowSeats[i]
                val occupied = s.isOccupied || taken.contains(s.seatNumber)

                if (!occupied && (currentRunLength == 0 || s.colIndex == rowSeats[i - 1].colIndex + 1)) {
                    if (currentRunLength == 0) currentRunStart = i
                    currentRunLength++
                } else if (!occupied) {
                    currentRunStart = i
                    currentRunLength = 1
                } else {
                    currentRunLength = 0
                }

                if (currentRunLength >= size) {
                    return rowSeats.subList(currentRunStart, currentRunStart + size)
                }
            }
        }
        return null
    }
}




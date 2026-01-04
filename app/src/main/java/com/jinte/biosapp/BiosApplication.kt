package com.jinte.biosapp

import android.app.Application
import com.jinte.biosapp.data.BiosDatabase
import com.jinte.biosapp.data.SeatRepository

/**
 * Application class van deze app.
 *
 * Ik gebruik dit als een soort “plek voor singletons”, zodat ik niet overal opnieuw dingen hoef aan te maken.
 * - `database`: de Room database (wordt pas gemaakt als je hem voor het eerst nodig hebt).
 * - `seatRepository`: helper-klasse die de DAO gebruikt.
 *
 * Staat in `AndroidManifest.xml` ingesteld met `android:name=".BiosApplication"`.
 */
class BiosApplication : Application() {
    /** Room database (lazy, dus pas bij eerste gebruik). */
    val database: BiosDatabase by lazy { BiosDatabase.build(this) }

    /** Repository = tussenlaag tussen ViewModel en Room. */
    val seatRepository: SeatRepository by lazy { SeatRepository(database.seatDao()) }
}




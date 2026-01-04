package com.jinte.biosapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SeatEntity::class],
    version = 1,
    exportSchema = false,
)
/**
 * Room database van de app (demo).
 *
 * `fallbackToDestructiveMigration()` is hier “lekker makkelijk”:
 * als het schema verandert, gooit hij de database weg en maakt hij een nieuwe.
 */
abstract class BiosDatabase : RoomDatabase() {
    abstract fun seatDao(): SeatDao

    companion object {
        /** Bouwt de database (bestand heet `bios.db`). */
        fun build(context: Context): BiosDatabase =
            Room.databaseBuilder(context, BiosDatabase::class.java, "bios.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}




package com.jinte.biosapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jinte.biosapp.data.SeatRepository

/**
 * Kleine helper om de `BiosViewModel` te kunnen maken mét constructor-parameter.
 */
class BiosViewModelFactory(
    private val seatRepository: SeatRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BiosViewModel::class.java)) {
            return BiosViewModel(seatRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}




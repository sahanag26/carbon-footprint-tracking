package com.example.carbonfootprinttracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.carbonfootprinttracker.data.CarbonDatabase

class CarbonViewModelFactory(
    private val database: CarbonDatabase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(CarbonViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CarbonViewModel(database) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
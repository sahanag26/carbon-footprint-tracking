package com.example.carbonfootprinttracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carbonfootprinttracker.data.CarbonDatabase
import com.example.carbonfootprinttracker.data.CarbonRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CarbonViewModel(
    private val database: CarbonDatabase
) : ViewModel() {

    private val _records = MutableStateFlow<List<CarbonRecord>>(emptyList())
    val records: StateFlow<List<CarbonRecord>> = _records

    fun saveRecord(
        date: String,
        transportation: Double,
        electricity: Double,
        food: Double,
        other: Double
    ) {

        val total =
            transportation +
                    electricity +
                    food +
                    other

        val record = CarbonRecord(
            date = date,
            transportation = transportation,
            electricity = electricity,
            food = food,
            other = other,
            total = total
        )

        viewModelScope.launch {
            database.carbonDao().insertRecord(record)
            loadRecords()
        }
    }

    fun loadRecords() {
        viewModelScope.launch {
            _records.value = database.carbonDao().getAllRecords()
        }
    }
}
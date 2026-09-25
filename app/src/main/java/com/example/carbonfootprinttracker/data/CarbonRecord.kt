package com.example.carbonfootprinttracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "carbon_records")
data class CarbonRecord(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val date: String,

    val transportation: Double,

    val electricity: Double,

    val food: Double,

    val other: Double,

    val total: Double
)
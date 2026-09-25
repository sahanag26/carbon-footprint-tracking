package com.example.carbonfootprinttracker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface CarbonDao {

    @Insert
    suspend fun insertRecord(record: CarbonRecord)

    @Query("SELECT * FROM carbon_records ORDER BY id DESC")
    suspend fun getAllRecords(): List<CarbonRecord>
}
package com.example.carbonfootprinttracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CarbonRecord::class],
    version = 1,
    exportSchema = false
)
abstract class CarbonDatabase : RoomDatabase() {

    abstract fun carbonDao(): CarbonDao

    companion object {

        @Volatile
        private var INSTANCE: CarbonDatabase? = null

        fun getDatabase(context: Context): CarbonDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CarbonDatabase::class.java,
                    "carbon_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
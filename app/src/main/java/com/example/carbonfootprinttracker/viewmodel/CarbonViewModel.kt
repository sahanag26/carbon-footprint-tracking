package com.example.carbonfootprinttracker.viewmodel
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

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
    fun exportRecordsToDownloads(
        context: Context,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val records = database.carbonDao().getAllRecords()

                if (records.isEmpty()) {
                    onResult("No records available to export.")
                    return@launch
                }

                val fileName = "carbon_records.csv"
                val resolver = context.contentResolver

                val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                        put(
                            MediaStore.MediaColumns.RELATIVE_PATH,
                            Environment.DIRECTORY_DOWNLOADS
                        )
                    }

                    resolver.insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        values
                    )
                } else {
                    null
                }

                if (uri == null) {
                    onResult(
                        "Export unavailable on this Android version. Please use the alternative export method."
                    )
                    return@launch
                }

                val outputStream = resolver.openOutputStream(uri)

                if (outputStream == null) {
                    onResult("Export failed: Could not open the CSV file.")
                    return@launch
                }

                outputStream.bufferedWriter().use { writer ->
                    writer.write(
                        "id,date,transportation,electricity,food,other,total\n"
                    )

                    records.forEach { record ->
                        writer.write(
                            "${record.id},${record.date}," +
                                    "${record.transportation}," +
                                    "${record.electricity}," +
                                    "${record.food}," +
                                    "${record.other}," +
                                    "${record.total}\n"
                        )
                    }
                }

                onResult(
                    "Export successful! ${records.size} records saved to Downloads/$fileName"
                )

            } catch (e: Exception) {
                onResult("Export failed: ${e.message}")
            }
        }
    }
}
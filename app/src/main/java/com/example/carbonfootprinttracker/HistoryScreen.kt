package com.example.carbonfootprinttracker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carbonfootprinttracker.viewmodel.CarbonViewModel

@Composable
fun HistoryScreen(
    viewModel: CarbonViewModel,
    onBack: () -> Unit
) {

    val records by viewModel.records.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadRecords()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        Text(
            text = "📋 Carbon History",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        if (records.isEmpty()) {

            Text(
                text = "No records saved yet.",
                fontSize = 18.sp
            )

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                items(records) { record ->

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {

                        Text(
                            text = "Date: ${record.date}",
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Transportation: %.2f kg CO₂"
                                .format(record.transportation)
                        )

                        Text(
                            text = "Electricity: %.2f kg CO₂"
                                .format(record.electricity)
                        )

                        Text(
                            text = "Food: %.2f kg CO₂"
                                .format(record.food)
                        )

                        Text(
                            text = "Other: %.2f kg CO₂"
                                .format(record.other)
                        )

                        Text(
                            text = "Total: %.2f kg CO₂"
                                .format(record.total),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("← Back")
        }
    }
}
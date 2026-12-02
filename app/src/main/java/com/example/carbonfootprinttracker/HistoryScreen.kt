package com.example.carbonfootprinttracker

import android.widget.Toast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.setValue

import com.example.carbonfootprinttracker.viewmodel.CarbonViewModel


@Composable
fun HistoryScreen(
    viewModel: CarbonViewModel,
    onBack: () -> Unit
) {

    val records by viewModel.records.collectAsState()

    val context = LocalContext.current

    var exportMessage by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {
        viewModel.loadRecords()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8F3))
            .padding(20.dp)
    ) {

        // Heading
        Text(
            text = "📋 Carbon History",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF14532D)
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Text(
            text = "View your previously saved carbon records",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Spacer(
            modifier = Modifier.height(18.dp)
        )

        // History records
        if (records.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(18.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Text(
                    text = "🌱 No records saved yet.\nCalculate and save your daily emissions to see your history.",

                    fontSize = 16.sp,

                    color = Color(0xFF166534),

                    modifier = Modifier.padding(20.dp)
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),

                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                items(records) { record ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(18.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),

                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 3.dp
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(18.dp),

                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {

                            // Date
                            Text(
                                text = "📅 ${record.date}",

                                fontSize = 17.sp,

                                fontWeight = FontWeight.Bold,

                                color = Color(0xFF14532D)
                            )

                            HorizontalDivider(
                                color = Color(0xFFE5E7EB)
                            )

                            // Category emissions
                            HistoryRow(
                                name = "🚗 Transportation",
                                value = record.transportation
                            )

                            HistoryRow(
                                name = "⚡ Electricity",
                                value = record.electricity
                            )

                            HistoryRow(
                                name = "🍽️ Food",
                                value = record.food
                            )

                            HistoryRow(
                                name = "♻️ Other Activities",
                                value = record.other
                            )

                            HorizontalDivider(
                                color = Color(0xFFE5E7EB)
                            )

                            // Total emission
                            Text(
                                text = "🌍 Total: %.2f kg CO₂e"
                                    .format(record.total),

                                fontSize = 19.sp,

                                fontWeight = FontWeight.Bold,

                                color = Color(0xFF166534)
                            )
                        }
                    }
                }
            }
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        // Export CSV
        Button(
            onClick = {

                Toast.makeText(
                    context,
                    "Export started...",
                    Toast.LENGTH_SHORT
                ).show()

                viewModel.exportRecordsToDownloads(context) { message ->

                    exportMessage = message

                    Toast.makeText(
                        context,
                        message,
                        Toast.LENGTH_LONG
                    ).show()
                }
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),

            shape = RoundedCornerShape(16.dp)
        ) {

            Text(
                text = "📥 Export History as CSV",

                fontSize = 16.sp,

                fontWeight = FontWeight.Bold
            )
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        // Back button
        OutlinedButton(
            onClick = onBack,

            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),

            shape = RoundedCornerShape(14.dp)
        ) {

            Text("← Back")
        }
    }
}


/* ---------------- HISTORY ROW ---------------- */

@Composable
fun HistoryRow(
    name: String,
    value: Double
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = name,

            fontSize = 14.sp,

            color = Color.DarkGray
        )

        Text(
            text = "%.2f kg".format(value),

            fontSize = 14.sp,

            fontWeight = FontWeight.Medium,

            color = Color(0xFF166534)
        )
    }
}
package com.example.carbonfootprinttracker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carbonfootprinttracker.viewmodel.CarbonViewModel
import java.text.SimpleDateFormat
import java.util.Locale

private val AnalysisGreen = Color(0xFF166534)
private val AnalysisLightGreen = Color(0xFFF1F8F3)
private val AnalysisCardGreen = Color(0xFFE8F5E9)

@Composable
fun AnalysisScreen(
    viewModel: CarbonViewModel,
    onBack: () -> Unit
) {
    val records by viewModel.records.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadRecords()
    }

    val totalEmissions = records.sumOf { it.total }

    val averageEmissions = if (records.isNotEmpty()) {
        totalEmissions / records.size
    } else {
        0.0
    }

    val transportationTotal = records.sumOf { it.transportation }
    val electricityTotal = records.sumOf { it.electricity }
    val foodTotal = records.sumOf { it.food }
    val otherTotal = records.sumOf { it.other }

    val categories = listOf(
        "Transportation" to transportationTotal,
        "Electricity" to electricityTotal,
        "Food" to foodTotal,
        "Other Activities" to otherTotal
    )

    val highestCategory = categories.maxByOrNull { it.second }

    val recommendation = when (highestCategory?.first) {
        "Transportation" ->
            "Consider using public transport, carpooling, walking, or cycling for suitable journeys."

        "Electricity" ->
            "Switch off unused lights and appliances, and choose energy-efficient devices when possible."

        "Food" ->
            "Plan meals carefully, avoid food waste, and store food properly."

        "Other Activities" ->
            "Reduce waste by reusing items, separating recyclable materials, and avoiding unnecessary disposables."

        else ->
            "Save your carbon footprint records to receive a personalized reduction suggestion."
    }

    val status = when {
        averageEmissions < 10 -> "Low"
        averageEmissions < 20 -> "Moderate"
        else -> "High"
    }

    // Parse saved dates.
    val dateParser = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())

    val parsedRecords = records.mapNotNull { record ->
        runCatching {
            dateParser.parse(record.date)
        }.getOrNull()?.let { parsedDate ->
            Triple(parsedDate, record.total, record.date)
        }
    }

    // Daily emissions.
    val dailyTotals = parsedRecords
        .groupBy {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                .format(it.first)
        }
        .map { (dateKey, items) ->
            val date = items.first().first
            val displayDate =
                SimpleDateFormat("dd MMM", Locale.getDefault()).format(date)

            dateKey to (displayDate to items.sumOf { it.second })
        }
        .sortedBy { it.first }
        .takeLast(7)
        .map { it.second }

    // Monthly emissions.
    val monthlyTotals = parsedRecords
        .groupBy {
            SimpleDateFormat("yyyy-MM", Locale.getDefault())
                .format(it.first)
        }
        .map { (monthKey, items) ->
            val date = items.first().first
            val displayMonth =
                SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(date)

            monthKey to (displayMonth to items.sumOf { it.second })
        }
        .sortedBy { it.first }
        .takeLast(6)
        .map { it.second }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AnalysisLightGreen)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "📊 Carbon Footprint Analysis",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = AnalysisGreen
        )

        Text(
            text = "Understand and monitor your carbon emissions",
            fontSize = 15.sp,
            color = Color.DarkGray
        )

        if (records.isEmpty()) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Text(
                    text = "🌱 No saved records available.\n\nCalculate your carbon footprint and save a record to view your analysis.",
                    modifier = Modifier.padding(20.dp),
                    fontSize = 16.sp,
                    color = AnalysisGreen
                )
            }

        } else {

            AnalysisCard(
                title = "📁 Total Saved Records",
                value = records.size.toString()
            )

            AnalysisCard(
                title = "🌍 Total Recorded Emissions",
                value = "%.2f kg CO₂e".format(totalEmissions)
            )

            AnalysisCard(
                title = "📈 Average Emissions Per Record",
                value = "%.2f kg CO₂e".format(averageEmissions)
            )

            AnalysisCard(
                title = "🌿 Average Emission Classification",
                value = status
            )

            SectionHeading("Category-wise Emission Comparison")

            AnalysisChartCard {
                EmissionBarChart(categories)
            }

            SectionHeading("Category-wise Emission Distribution")

            AnalysisChartCard {
                EmissionPieChart(categories)
            }

            SectionHeading("Daily Emission Analysis")

            if (dailyTotals.isEmpty()) {
                Text(
                    "No records with a valid date are available for daily analysis.",
                    color = Color.DarkGray
                )
            } else {
                AnalysisChartCard {
                    Text(
                        text = "Emissions by Day",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AnalysisGreen
                    )

                    Spacer(Modifier.height(12.dp))

                    EmissionBarChart(dailyTotals)
                }
            }

            SectionHeading("Monthly Emission Analysis")

            if (monthlyTotals.isEmpty()) {
                Text(
                    "No records with a valid date are available for monthly analysis.",
                    color = Color.DarkGray
                )
            } else {
                AnalysisChartCard {
                    Text(
                        text = "Emissions by Month",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AnalysisGreen
                    )

                    Spacer(Modifier.height(12.dp))

                    EmissionBarChart(monthlyTotals)
                }
            }

            SectionHeading("Category-wise Details")

            categories.forEach { category ->

                val percentage = if (totalEmissions > 0) {
                    category.second / totalEmissions * 100
                } else {
                    0.0
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = category.first,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = AnalysisGreen
                        )

                        Text(
                            text = "%.2f kg CO₂e".format(category.second),
                            fontSize = 16.sp,
                            color = Color.DarkGray
                        )

                        Text(
                            text = "%.1f%% of total emissions".format(percentage),
                            fontSize = 14.sp,
                            color = Color.Gray
                        )

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp)
                        ) {
                            drawRoundRect(
                                color = AnalysisCardGreen,
                                size = size
                            )

                            val progress =
                                (percentage / 100.0).coerceIn(0.0, 1.0)

                            drawRoundRect(
                                color = AnalysisGreen,
                                size = Size(
                                    width = (size.width * progress).toFloat(),
                                    height = size.height
                                )
                            )
                        }
                    }
                }
            }

            SectionHeading("Highest Emission Category")

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AnalysisCardGreen
                )
            ) {
                Text(
                    text = highestCategory?.let {
                        "${it.first}: %.2f kg CO₂e".format(it.second)
                    } ?: "No category data available",
                    modifier = Modifier.padding(18.dp),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AnalysisGreen
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "🌱 Carbon Reduction Suggestion",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = AnalysisGreen
                    )

                    Text(
                        text = recommendation,
                        fontSize = 15.sp,
                        color = Color.DarkGray
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AnalysisGreen
            )
        ) {
            Text(
                text = "← Back",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SectionHeading(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = AnalysisGreen
    )
}

@Composable
private fun AnalysisChartCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
private fun EmissionBarChart(
    categories: List<Pair<String, Double>>
) {
    val maxValue = categories.maxOfOrNull { it.second }
        ?.coerceAtLeast(1.0) ?: 1.0

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        categories.forEach { category ->

            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = category.first,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(24.dp)
                    ) {
                        drawRoundRect(
                            color = AnalysisCardGreen,
                            size = size
                        )

                        val barWidth =
                            (category.second / maxValue)
                                .coerceIn(0.0, 1.0) * size.width

                        if (barWidth > 0) {
                            drawRoundRect(
                                color = AnalysisGreen,
                                size = Size(
                                    width = barWidth.toFloat(),
                                    height = size.height
                                )
                            )
                        }
                    }

                    Text(
                        text = "%.2f".format(category.second),
                        fontSize = 14.sp,
                        color = AnalysisGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Text(
            text = "Values are in kg CO₂e.",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
private fun AnalysisCard(
    title: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                color = Color.DarkGray
            )

            Text(
                text = value,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = AnalysisGreen
            )
        }
    }
}

@Composable
private fun EmissionPieChart(
    categories: List<Pair<String, Double>>
) {
    val positiveCategories = categories.filter { it.second > 0.0 }
    val total = positiveCategories.sumOf { it.second }

    if (total <= 0.0) {
        Text(
            "No emissions available for the pie chart.",
            color = Color.Gray
        )
        return
    }

    val chartColors = listOf(
        Color(0xFF388E3C),
        Color(0xFF1976D2),
        Color(0xFFFFA000),
        Color(0xFFD32F2F)
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            val diameter = minOf(size.width, size.height)
            val pieSize = Size(diameter, diameter)
            var startAngle = -90f

            positiveCategories.forEachIndexed { index, category ->

                val sweepAngle =
                    (category.second / total * 360.0).toFloat()

                drawArc(
                    color = chartColors[index % chartColors.size],
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = true,
                    size = pieSize,
                    topLeft = Offset(
                        x = (size.width - diameter) / 2f,
                        y = (size.height - diameter) / 2f
                    )
                )

                startAngle += sweepAngle
            }
        }

        positiveCategories.forEachIndexed { index, category ->

            val percentage = category.second / total * 100.0

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Canvas(
                    modifier = Modifier
                        .size(16.dp)
                ) {
                    drawRect(
                        color = chartColors[index % chartColors.size]
                    )
                }

                Text(
                    text = "${category.first}: " +
                            "%.2f kg CO₂e (%.1f%%)".format(
                                category.second,
                                percentage
                            ),
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }
        }
    }
}
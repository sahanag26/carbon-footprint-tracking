package com.example.carbonfootprinttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carbonfootprinttracker.data.CarbonDatabase
import com.example.carbonfootprinttracker.ui.theme.CarbonFootprintTrackerTheme
import com.example.carbonfootprinttracker.viewmodel.CarbonViewModel
import com.example.carbonfootprinttracker.viewmodel.CarbonViewModelFactory
import java.text.SimpleDateFormat
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.Card
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.draw.clip
import java.util.Date
import java.util.Locale


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            CarbonFootprintTrackerTheme {
                CarbonFootprintApp()
            }
        }
    }
}


/* ---------------- MAIN APP ---------------- */

@Composable
fun CarbonFootprintApp() {

    val context = LocalContext.current

    val database = remember {
        CarbonDatabase.getDatabase(context)
    }

    val carbonViewModel: CarbonViewModel = viewModel(
        factory = CarbonViewModelFactory(database)
    )

    var showInputScreen by remember {
        mutableStateOf(false)
    }

    var showHistory by remember {
        mutableStateOf(false)
    }

    var showAnalysis by remember {
        mutableStateOf(false)
    }

    var transportationEmission by remember {
        mutableStateOf(0.0)
    }

    var electricityEmission by remember {
        mutableStateOf(0.0)
    }

    var foodEmission by remember {
        mutableStateOf(0.0)
    }

    var otherEmission by remember {
        mutableStateOf(0.0)
    }
    val foodEmissions = remember {
        mutableStateMapOf<String, Double>()
    }

    val activityEmissions = remember {
        mutableStateMapOf<String, Double>()
    }


    // History screen
    if (showHistory) {

        HistoryScreen(
            viewModel = carbonViewModel,
            onBack = {
                showHistory = false
            }
        )

        return
    }


    // Analysis screen
    if (showAnalysis) {

        AnalysisScreen(
            viewModel = carbonViewModel,
            onBack = {
                showAnalysis = false
            }
        )

        return
    }


    // Home screen: only title and Get Started
    if (!showInputScreen) {

        HomeScreen(
            onGetStarted = {
                showInputScreen = true
            }
        )

    } else {

        ActivityInputScreen(
            transportationEmission = transportationEmission,
            electricityEmission = electricityEmission,
            foodEmission = foodEmission,
            otherEmission = otherEmission,
            foodEmissions=foodEmissions,
            activityEmissions=activityEmissions,

            onTransportationCalculated = {
                transportationEmission = it
            },

            onElectricityCalculated = {
                electricityEmission = it
            },

            onFoodCalculated = {
                foodEmission = it
            },

            onOtherCalculated = {
                otherEmission = it
            },

            onSaveRecord = {

                val date = SimpleDateFormat(
                    "dd-MM-yyyy",
                    Locale.getDefault()
                ).format(Date())

                carbonViewModel.saveRecord(
                    date = date,
                    transportation = transportationEmission,
                    electricity = electricityEmission,
                    food = foodEmission,
                    other = otherEmission
                )
            },

            onViewHistory = {
                showHistory = true
            },

            onViewAnalysis = {
                showAnalysis = true
            },

            onBack = {
                showInputScreen = false
            }
        )
    }
}


/* ---------------- HOME SCREEN ---------------- */

@Composable
fun HomeScreen(
    onGetStarted: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF064E3B),
                        Color(0xFF059669),
                        Color(0xFFD1FAE5)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // App icon
            Card(
                shape = RoundedCornerShape(35.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.18f)
                )
            ) {
                Text(
                    text = "🌍",
                    modifier = Modifier.padding(22.dp),
                    fontSize = 75.sp
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "CARBON FOOTPRINT",
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Text(
                text = "TRACKER & ANALYSIS",
                fontSize = 21.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFD1FAE5)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Track Today. Protect Tomorrow.",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Main information card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "🌱",
                        fontSize = 42.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Make Every Action Count!",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF065F46)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Monitor your daily activities, " +
                                "understand your carbon emissions " +
                                "and take steps towards a greener future.",
                        fontSize = 14.sp,
                        color = Color.DarkGray,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Feature highlights
                    HomeFeature("🚗", "Track Daily Activities")
                    Spacer(modifier = Modifier.height(12.dp))

                    HomeFeature("📊", "Analyze Carbon Emissions")
                    Spacer(modifier = Modifier.height(12.dp))

                    HomeFeature("🌿", "Discover Ways to Reduce Emissions")

                    Spacer(modifier = Modifier.height(26.dp))

                    Button(
                        onClick = onGetStarted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF047857)
                        )
                    ) {
                        Text(
                            text = "Get Started →",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Small Steps. Greener Tomorrow. 🌎",
                fontSize = 13.sp,
                color = Color(0xFF064E3B),
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun HomeFeature(
    icon: String,
    title: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = icon,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF166534)
        )
    }
}

/* ---------------- ACTIVITY INPUT SCREEN ---------------- */

@Composable
fun ActivityInputScreen(
    transportationEmission: Double,
    electricityEmission: Double,
    foodEmission: Double,
    otherEmission: Double,
    foodEmissions: MutableMap<String, Double>,
    activityEmissions: MutableMap<String, Double>,

    onTransportationCalculated: (Double) -> Unit,
    onElectricityCalculated: (Double) -> Unit,
    onFoodCalculated: (Double) -> Unit,
    onOtherCalculated: (Double) -> Unit,

    onSaveRecord: () -> Unit,
    onViewHistory: () -> Unit,
    onViewAnalysis: () -> Unit,
    onBack: () -> Unit
) {

    var showTransportation by remember {
        mutableStateOf(false)
    }

    var showElectricity by remember {
        mutableStateOf(false)
    }

    var showFood by remember {
        mutableStateOf(false)
    }

    var showOther by remember {
        mutableStateOf(false)
    }

    var showResults by remember {
        mutableStateOf(false)
    }


    if (showTransportation) {

        TransportationScreen(
            onBack = {
                showTransportation = false
            },
            onCalculated = {
                onTransportationCalculated(it)
            }
        )

        return
    }


    if (showElectricity) {

        ElectricityScreen(
            onBack = {
                showElectricity = false
            },
            onCalculated = {
                onElectricityCalculated(it)
            }
        )

        return
    }


    if (showFood) {

        FoodScreen(
            onBack = {
                showFood = false
            },
            onCalculated = {
                onFoodCalculated(it)
            },
            foodEmissions=foodEmissions
        )

        return
    }


    if (showOther) {

        OtherActivitiesScreen(
            onBack = {
                showOther = false
            },
            onCalculated = {
                onOtherCalculated(it)
            },
            activityEmissions=activityEmissions
        )

        return
    }


    if (showResults) {

        ResultsScreen(
            transportation = transportationEmission,
            electricity = electricityEmission,
            food = foodEmission,
            other = otherEmission,

            onSaveRecord = onSaveRecord,

            onBack = {
                showResults = false
            }
        )

        return
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8F3))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Hello! 🌿",
            fontSize = 16.sp,
            color = Color(0xFF388E3C)
        )

        Text(
            text = "Daily Activities",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF14532D)
        )

        Text(
            text = "Track your daily activities and understand your environmental impact.",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Calculate Your Footprint",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        @Composable
        fun ActivityCard(
            title: String,
            description: String,
            icon: String,
            onClick: () -> Unit
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick() },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = icon,
                        fontSize = 35.sp
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF14532D)
                        )

                        Text(
                            text = description,
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }

                    Text(
                        text = "→",
                        fontSize = 24.sp,
                        color = Color(0xFF16A34A)
                    )
                }
            }
        }

        ActivityCard(
            "Transportation",
            "Track your daily travel emissions",
            "🚗"
        ) {
            showTransportation = true
        }

        ActivityCard(
            "Electricity",
            "Calculate electricity consumption",
            "⚡"
        ) {
            showElectricity = true
        }

        ActivityCard(
            "Food",
            "Monitor your food-related emissions",
            "🍽️"
        ) {
            showFood = true
        }

        ActivityCard(
            "Other Activities",
            "Track waste and LPG emissions",
            "♻️"
        ) {
            showOther = true
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { showResults = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("📊 View Results", fontSize = 17.sp)
        }

        OutlinedButton(
            onClick = onViewHistory,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("📋 View History")
        }

        OutlinedButton(
            onClick = onViewAnalysis,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("📈 View Analysis")
        }

        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("← Back to Home")
        }
    }
    }

/* ---------------- TRANSPORTATION ---------------- */

@Composable
fun TransportationScreen(
    onBack: () -> Unit,
    onCalculated: (Double) -> Unit
) {
    var selectedVehicle by remember {
        mutableStateOf("Car")
    }

    var selectedCategory by remember {
        mutableStateOf("Sedan below 1600 CC - Petrol")
    }

    var distance by remember {
        mutableStateOf("")
    }

    var occupants by remember {
        mutableStateOf("")
    }

    var currentIndividualEmission by remember {
        mutableStateOf<Double?>(null)
    }

    var currentGroupEmission by remember {
        mutableStateOf<Double?>(null)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    val emissionsByVehicle = remember {
        mutableStateMapOf<String, Double>()
    }

    var vehicleMenuExpanded by remember {
        mutableStateOf(false)
    }

    var categoryMenuExpanded by remember {
        mutableStateOf(false)
    }

    val categories = when (selectedVehicle) {
        "Scooter" -> listOf(
            "Below 110 CC",
            "Below 150 CC"
        )

        "Motorcycle" -> listOf(
            "Below 100 CC",
            "Below 125 CC",
            "Below 135 CC",
            "Below 200 CC",
            "Below 300 CC",
            "Below 500 CC"
        )

        "Car" -> listOf(
            "Small below 800 CC - Petrol",
            "Small below 800 CC - CNG",
            "Small below 800 CC - LPG",
            "Hatchback below 1000 CC - Petrol",
            "Hatchback below 1400 CC - Petrol",
            "Premium hatchback below 1600 CC - Petrol",
            "Compact SUV below 1600 CC - Petrol",
            "Gypsy 1298 CC - Petrol",
            "Sedan below 1400 CC - Petrol",
            "Sedan below 1600 CC - Petrol",
            "Sedan below 2000 CC - Petrol",
            "Sedan below 2500 CC - Petrol",
            "SUV below 3000 CC - Petrol",
            "MUV below 2000 CC - Petrol",
            "Premium SUV below 2000 CC",
            "Premium SUV below 3000 CC",
            "Premium SUV above 3000 CC",
            "Premium sedan below 2000 CC",
            "Premium sedan below 3000 CC",
            "Premium sedan above 3000 CC",
            "Hybrid below 2000 CC"
        )

        "Auto-rickshaw" -> listOf(
            "Petrol",
            "Diesel",
            "CNG"
        )

        "Bus" -> listOf(
            "Intracity Bus"
        )

        "Train" -> listOf(
            "Non-suburban Train",
            "Suburban Train"
        )

        else -> emptyList()
    }

    val factors = mapOf(
        "Below 110 CC" to 0.0368,
        "Below 150 CC" to 0.0387,

        "Below 100 CC" to 0.0358,
        "Below 125 CC" to 0.0319,
        "Below 135 CC" to 0.0356,
        "Below 200 CC" to 0.0458,
        "Below 300 CC" to 0.0595,
        "Below 500 CC" to 0.0597,

        "Small below 800 CC - Petrol" to 0.111,
        "Small below 800 CC - CNG" to 0.068,
        "Small below 800 CC - LPG" to 0.149,
        "Hatchback below 1000 CC - Petrol" to 0.127,
        "Hatchback below 1400 CC - Petrol" to 0.140,
        "Premium hatchback below 1600 CC - Petrol" to 0.162,
        "Compact SUV below 1600 CC - Petrol" to 0.166,
        "Gypsy 1298 CC - Petrol" to 0.204,
        "Sedan below 1400 CC - Petrol" to 0.153,
        "Sedan below 1600 CC - Petrol" to 0.153,
        "Sedan below 2000 CC - Petrol" to 0.161,
        "Sedan below 2500 CC - Petrol" to 0.176,
        "SUV below 3000 CC - Petrol" to 0.213,
        "MUV below 2000 CC - Petrol" to 0.230,
        "Premium SUV below 2000 CC" to 0.208,
        "Premium SUV below 3000 CC" to 0.279,
        "Premium SUV above 3000 CC" to 0.289,
        "Premium sedan below 2000 CC" to 0.207,
        "Premium sedan below 3000 CC" to 0.209,
        "Premium sedan above 3000 CC" to 0.270,
        "Hybrid below 2000 CC" to 0.103,

        "Petrol" to 0.1135,
        "Diesel" to 0.1322,
        "CNG" to 0.10768,

        "Intracity Bus" to 0.015161,
        "Non-suburban Train" to 0.007837,
        "Suburban Train" to 0.007976
    )

    val selectedFactor = factors[selectedCategory] ?: 0.0

    val isPublicTransport =
        selectedVehicle == "Bus" ||
                selectedVehicle == "Train"

    val emissionUnit = if (isPublicTransport) {
        "kg CO₂/passenger-km"
    } else {
        "kg CO₂/vehicle-km"
    }

    val vehicleIcon = when (selectedVehicle) {
        "Scooter" -> "🛵"
        "Motorcycle" -> "🏍️"
        "Car" -> "🚗"
        "Auto-rickshaw" -> "🛺"
        "Bus" -> "🚌"
        "Train" -> "🚆"
        else -> "🚘"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8F3))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Heading
        Text(
            text = "🚗 Transportation",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF14532D)
        )

        Text(
            text = "Calculate your travel carbon footprint",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        // Vehicle selection
        Text(
            text = "🚘 Select Vehicle",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF166534)
        )

        Box {
            OutlinedButton(
                onClick = {
                    vehicleMenuExpanded = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "$vehicleIcon $selectedVehicle",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF14532D)
                )
            }

            DropdownMenu(
                expanded = vehicleMenuExpanded,
                onDismissRequest = {
                    vehicleMenuExpanded = false
                }
            ) {
                listOf(
                    "Scooter",
                    "Motorcycle",
                    "Car",
                    "Auto-rickshaw",
                    "Bus",
                    "Train"
                ).forEach { vehicle ->

                    DropdownMenuItem(
                        text = {
                            val icon = when (vehicle) {
                                "Scooter" -> "🛵"
                                "Motorcycle" -> "🏍️"
                                "Car" -> "🚗"
                                "Auto-rickshaw" -> "🛺"
                                "Bus" -> "🚌"
                                "Train" -> "🚆"
                                else -> "🚘"
                            }

                            Text("$icon $vehicle")
                        },
                        onClick = {
                            selectedVehicle = vehicle

                            selectedCategory = when (vehicle) {
                                "Scooter" -> "Below 110 CC"
                                "Motorcycle" -> "Below 100 CC"
                                "Car" ->
                                    "Sedan below 1600 CC - Petrol"
                                "Auto-rickshaw" -> "Petrol"
                                "Bus" -> "Intracity Bus"
                                "Train" -> "Non-suburban Train"
                                else -> ""
                            }

                            distance = ""
                            occupants = ""
                            currentIndividualEmission = null
                            currentGroupEmission = null
                            errorMessage = ""



                            vehicleMenuExpanded = false
                        }
                    )
                }
            }
        }

        // Vehicle category
        Text(
            text = "⚙️ Vehicle Category",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF166534)
        )

        Box {
            OutlinedButton(
                onClick = {
                    categoryMenuExpanded = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "$vehicleIcon $selectedCategory",
                    fontSize = 13.sp,
                    color = Color(0xFF14532D)
                )
            }

            DropdownMenu(
                expanded = categoryMenuExpanded,
                onDismissRequest = {
                    categoryMenuExpanded = false
                },
                modifier = Modifier.heightIn(max = 300.dp)
            ) {
                categories.forEach { category ->

                    DropdownMenuItem(
                        text = {
                            Text(category)
                        },
                        onClick = {
                            selectedCategory = category

                            currentIndividualEmission = null
                            currentGroupEmission = null
                            errorMessage = ""

                            categoryMenuExpanded = false
                        }
                    )
                }
            }
        }

        // Distance input
        OutlinedTextField(
            value = distance,
            onValueChange = {
                distance = it
                currentIndividualEmission = null
                currentGroupEmission = null
                errorMessage = ""
            },
            label = {
                Text("📍 Distance travelled (km)")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            )
        )

        // Number of people input
        OutlinedTextField(
            value = occupants,
            onValueChange = {
                occupants = it
                currentIndividualEmission = null
                currentGroupEmission = null
                errorMessage = ""
            },
            label = {
                Text(
                    if (isPublicTransport) {
                        "Number of passengers"
                    } else {
                        "Number of people, including driver"
                    }
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )

        // Emission factor
        Text(
            text = "Emission factor: $selectedFactor $emissionUnit",
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF166534)
        )

        // Calculate button
        Button(
            onClick = {
                val km = distance.toDoubleOrNull()
                val people = occupants.toIntOrNull()

                when {
                    km == null || !km.isFinite() || km <= 0 -> {
                        errorMessage =
                            "Enter a valid distance greater than zero."

                        currentIndividualEmission = null
                        currentGroupEmission = null
                    }

                    people == null || people <= 0 -> {
                        errorMessage =
                            "Enter a valid number of people."

                        currentIndividualEmission = null
                        currentGroupEmission = null
                    }

                    selectedFactor <= 0 -> {
                        errorMessage =
                            "Please select a valid vehicle category."

                        currentIndividualEmission = null
                        currentGroupEmission = null
                    }

                    else -> {
                        val individualEmission =
                            if (isPublicTransport) {
                                km * selectedFactor
                            } else {
                                km * selectedFactor / people
                            }

                        val groupEmission =
                            if (isPublicTransport) {
                                individualEmission * people
                            } else {
                                km * selectedFactor
                            }

                        currentIndividualEmission =
                            individualEmission

                        currentGroupEmission =
                            groupEmission

                        emissionsByVehicle[selectedVehicle] =
                            (emissionsByVehicle[selectedVehicle] ?:0.0)+individualEmission

                        onCalculated(
                            emissionsByVehicle.values.sum()
                        )

                        errorMessage = ""
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "🌱 Calculate Emissions",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Error message
        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Individual emission result
        currentIndividualEmission?.let { emission ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFDCFCE7)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "🌿 Individual Emissions",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF14532D)
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "${String.format("%.3f", emission)} kg CO₂",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF166534)
                    )
                }
            }
        }

        // Group emission result
        currentGroupEmission?.let { emission ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {
                    Text(
                        text = "👥 Total Group Emissions",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF14532D)
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "${String.format("%.3f", emission)} kg CO₂",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF166534)
                    )
                }
            }
        }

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
/* ---------------- ELECTRICITY ---------------- */

@Composable
fun ElectricityScreen(
    onBack: () -> Unit,
    onCalculated: (Double) -> Unit
) {

    var electricity by remember {
        mutableStateOf("")
    }

    var emission by remember {
        mutableStateOf<Double?>(null)
    }
    val emissionsByActivity=remember{
        mutableStateMapOf<String,Double>()
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8F3))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Heading
        Text(
            text = "⚡ Electricity",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF14532D)
        )

        Text(
            text = "Calculate your electricity carbon footprint",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        // Section title
        Text(
            text = "💡 Electricity Consumption",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF166534)
        )

        // Electricity input
        OutlinedTextField(
            value = electricity,

            onValueChange = {
                electricity = it
                emission = null
                errorMessage = ""
            },

            label = {
                Text("⚡ Electricity consumed (kWh)")
            },

            modifier = Modifier.fillMaxWidth(),

            singleLine = true,

            shape = RoundedCornerShape(16.dp),

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            )
        )

        // Emission factor
        Text(
            text = "Emission factor: 0.82 kg CO₂/kWh",
            fontSize = 14.sp,
            color = Color(0xFF166534)
        )

        // Calculate button
        Button(
            onClick = {

                val kwh = electricity.toDoubleOrNull()

                if (kwh == null || !kwh.isFinite() || kwh <= 0) {

                    errorMessage =
                        "Please enter a valid electricity consumption."

                    emission = null

                } else {

                    val calculatedEmission = kwh * 0.82

                    emission = calculatedEmission

                    onCalculated(calculatedEmission)

                    errorMessage = ""
                }
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),

            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "🌱 Calculate Emissions",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Error message
        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Result card
        emission?.let {

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(18.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFDCFCE7)
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = "🌿 Estimated Emissions",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF14532D)
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "%.2f kg CO₂".format(it),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF166534)
                    )
                }
            }
        }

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


/* ---------------- FOOD ---------------- */

@Composable
fun FoodScreen(
    onBack: () -> Unit,
    onCalculated: (Double) -> Unit,
    foodEmissions:MutableMap<String,Double>
) {

    var selectedFood by remember {
        mutableStateOf("Rice")
    }

    var quantity by remember {
        mutableStateOf("")
    }

    var emission by remember {
        mutableStateOf<Double?>(null)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }


    val foodOptions = listOf(
        "Rice",
        "Wheat",
        "Potato",
        "Milk"
    )

    val emissionFactor = when (selectedFood) {
        "Rice" -> 5.65
        "Wheat" -> 0.34
        "Potato" -> 0.22
        "Milk" -> 2.42
        else -> 0.0
    }

    val foodIcon = when (selectedFood) {
        "Rice" -> "🍚"
        "Wheat" -> "🌾"
        "Potato" -> "🥔"
        "Milk" -> "🥛"
        else -> "🍽️"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8F3))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Heading
        Text(
            text = "🍽️ Food",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF14532D)
        )

        Text(
            text = "Calculate the carbon footprint of your food consumption",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        // Food selection
        Text(
            text = "🥗 Select Food Item",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF166534)
        )

        // Food options
        foodOptions.forEach { food ->

            val icon = when (food) {
                "Rice" -> "🍚"
                "Wheat" -> "🌾"
                "Potato" -> "🥔"
                "Milk" -> "🥛"
                else -> "🍽️"
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedFood = food
                        quantity = ""
                        emission = null
                        errorMessage = ""
                    },

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = if (selectedFood == food) {
                        Color(0xFFDCFCE7)
                    } else {
                        Color.White
                    }
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected = selectedFood == food,

                        onClick = {
                            selectedFood = food
                            quantity = ""
                            emission = null
                            errorMessage = ""
                        }
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        text = "$icon $food",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF14532D)
                    )
                }
            }
        }

        // Quantity input
        Text(
            text = "⚖️ Enter Quantity",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF166534)
        )

        OutlinedTextField(
            value = quantity,

            onValueChange = {
                quantity = it
                emission = null
                errorMessage = ""
            },

            label = {
                Text("Quantity (kg)")
            },

            modifier = Modifier.fillMaxWidth(),

            singleLine = true,

            shape = RoundedCornerShape(16.dp),

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            )
        )

        // Emission factor
        Text(
            text = "Emission factor: $emissionFactor kg CO₂e/kg",
            fontSize = 14.sp,
            color = Color(0xFF166534)
        )

        // Calculate button
        Button(
            onClick = {

                val quantityValue = quantity.toDoubleOrNull()

                if (
                    quantityValue == null ||
                    !quantityValue.isFinite() ||
                    quantityValue <= 0
                ) {

                    errorMessage =
                        "Please enter a valid quantity greater than zero."

                    emission = null

                } else {

                    val calculatedEmission =
                        quantityValue * emissionFactor

                    emission = calculatedEmission
                    foodEmissions[selectedFood]=calculatedEmission

                    onCalculated(foodEmissions.values.sum())

                    errorMessage = ""
                }
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),

            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "🌱 Calculate Emissions",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Error message
        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Result card
        emission?.let {

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(18.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFDCFCE7)
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = "$foodIcon $selectedFood Emissions",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF14532D)
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "%.2f kg CO₂e".format(it),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF166534)
                    )
                }
            }
        }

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

/* ---------------- OTHER ACTIVITIES ---------------- */

@Composable
fun OtherActivitiesScreen(
    onBack: () -> Unit,
    onCalculated: (Double) -> Unit,
    activityEmissions:MutableMap<String,Double>
) {

    var selectedActivity by remember {
        mutableStateOf("LPG")
    }

    var selectedWasteMethod by remember {
        mutableStateOf("Landfill")
    }

    var quantity by remember {
        mutableStateOf("")
    }

    var emission by remember {
        mutableStateOf<Double?>(null)
    }



    var errorMessage by remember {
        mutableStateOf("")
    }

    val activityOptions = listOf(
        "LPG",
        "Organic Waste"
    )

    val wasteMethods = listOf(
        "Landfill",
        "Composting"
    )

    val emissionFactor =
        if (selectedActivity == "LPG") {
            3.13
        } else {
            when (selectedWasteMethod) {
                "Landfill" -> 1.29
                "Composting" -> 0.32
                else -> 0.0
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8F3))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Heading
        Text(
            text = "♻️ Other Activities",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF14532D)
        )

        Text(
            text = "Calculate emissions from LPG and waste activities",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        // Activity selection
        Text(
            text = "🌱 Select Activity",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF166534)
        )

        activityOptions.forEach { activity ->

            val icon = if (activity == "LPG") {
                "🔥"
            } else {
                "♻️"
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedActivity = activity
                        quantity = ""
                        emission = null
                        errorMessage = ""
                    },

                shape = RoundedCornerShape(16.dp),

                colors = CardDefaults.cardColors(
                    containerColor = if (selectedActivity == activity) {
                        Color(0xFFDCFCE7)
                    } else {
                        Color.White
                    }
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected = selectedActivity == activity,

                        onClick = {
                            selectedActivity = activity
                            quantity = ""
                            emission = null
                            errorMessage = ""
                        }
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        text = "$icon $activity",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF14532D)
                    )
                }
            }
        }

        // Waste treatment method
        if (selectedActivity == "Organic Waste") {

            Text(
                text = "🗑️ Waste Treatment Method",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF166534)
            )

            wasteMethods.forEach { method ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedWasteMethod = method
                            emission = null
                            errorMessage = ""
                        },

                    shape = RoundedCornerShape(16.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedWasteMethod == method) {
                            Color(0xFFDCFCE7)
                        } else {
                            Color.White
                        }
                    )
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),

                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        RadioButton(
                            selected = selectedWasteMethod == method,

                            onClick = {
                                selectedWasteMethod = method
                                emission = null
                                errorMessage = ""
                            }
                        )

                        Spacer(
                            modifier = Modifier.width(8.dp)
                        )

                        Text(
                            text = if (method == "Landfill") {
                                "🗑️ Landfill"
                            } else {
                                "🌿 Composting"
                            },

                            fontSize = 17.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF14532D)
                        )
                    }
                }
            }
        }

        // Quantity input
        Text(
            text = "⚖️ Enter Quantity",
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF166534)
        )

        OutlinedTextField(
            value = quantity,

            onValueChange = {
                quantity = it
                emission = null
                errorMessage = ""
            },

            label = {
                Text(
                    if (selectedActivity == "LPG") {
                        "LPG used (kg)"
                    } else {
                        "Organic waste (kg)"
                    }
                )
            },

            modifier = Modifier.fillMaxWidth(),

            singleLine = true,

            shape = RoundedCornerShape(16.dp),

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            )
        )

        // Emission factor
        Text(
            text = "Emission factor: $emissionFactor ${
                if (selectedActivity == "LPG") "kg CO₂/kg" else "kg CO₂e/kg"
            }",
            fontSize = 14.sp,
            color = Color(0xFF166534)
        )

        // Calculate button
        Button(
            onClick = {

                val quantityValue = quantity.toDoubleOrNull()

                if (
                    quantityValue == null ||
                    !quantityValue.isFinite() ||
                    quantityValue <= 0
                ) {

                    errorMessage =
                        "Please enter a valid quantity greater than zero."

                    emission = null

                } else {

                    val calculatedEmission =
                        quantityValue * emissionFactor

                    emission = calculatedEmission
                    val activityKey=if(selectedActivity=="LPG")
                    {
                        "LPG"
                    } else{
                        selectedWasteMethod
                    }
                    activityEmissions[activityKey]=calculatedEmission
                    onCalculated(activityEmissions.values.sum())


                    errorMessage = ""
                }
            },

            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),

            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "🌱 Calculate Emissions",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Error message
        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Result card
        emission?.let {

            Card(
                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(18.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFDCFCE7)
                )
            ) {

                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = "🌿 Estimated Emissions",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF14532D)
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "%.2f %s".format(
                            it, "kg CO₂e"),

                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF166534)
                    )
                }
            }
        }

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


/* ---------------- RESULTS ---------------- */

@Composable
fun ResultsScreen(
    transportation: Double,
    electricity: Double,
    food: Double,
    other: Double,
    onSaveRecord: () -> Unit,
    onBack: () -> Unit
) {

    val total = transportation + electricity + food + other

    val status = when {
        total < 10 -> "Low"
        total < 20 -> "Moderate"
        else -> "High"
    }

    val statusColor = when (status) {
        "Low" -> Color(0xFF16A34A)
        "Moderate" -> Color(0xFFF59E0B)
        else -> Color(0xFFDC2626)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF1F8F3))
            .verticalScroll(rememberScrollState())
            .padding(20.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Heading
        Text(
            text = "📊 Carbon Footprint Results",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF14532D)
        )

        Text(
            text = "Your daily carbon emission summary",
            fontSize = 14.sp,
            color = Color.DarkGray
        )

        // Total emission gradient card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF166534),
                                Color(0xFF22C55E)
                            )
                        )
                    )
                    .padding(24.dp),

                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "🌍 Total Carbon Footprint",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )

                Spacer(
                    modifier = Modifier.height(12.dp)
                )

                Text(
                    text = "%.2f".format(total),
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = "kg CO₂e",
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }

        // Status card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),

                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Column {
                    Text(
                        text = "Emission Status",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF14532D)
                    )

                    Text(
                        text = "Based on your calculated emissions",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Text(
                    text = status,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
        }

        // Category heading
        Text(
            text = "📈 Category-wise Breakdown",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF14532D)
        )

        // Category cards
        ResultRow(
            name = "Transportation",
            value = transportation,
            total = total,
            icon = "🚗"
        )

        ResultRow(
            name = "Electricity",
            value = electricity,
            total = total,
            icon = "⚡"
        )

        ResultRow(
            name = "Food",
            value = food,
            total = total,
            icon = "🍽️"
        )

        ResultRow(
            name = "Other Activities",
            value = other,
            total = total,
            icon = "♻️"
        )

        // Save button
        Button(
            onClick = onSaveRecord,
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "💾 Save Today's Record",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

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


/* ---------------- RESULT ROW ---------------- */

@Composable
fun ResultRow(
    name: String,
    value: Double,
    total: Double,
    icon: String
) {

    val percentage = if (total > 0) {
        (value / total).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "$icon $name",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF14532D)
                )

                Text(
                    text = "%.2f kg".format(value),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF166534)
                )
            }

            // Emission progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE5E7EB))
            ) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth(percentage)
                        .fillMaxHeight()
                        .background(
                            Color(0xFF22C55E),
                            RoundedCornerShape(10.dp)
                        )
                )
            }

            Text(
                text = "${(percentage * 100).toInt()}% of total emissions",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}
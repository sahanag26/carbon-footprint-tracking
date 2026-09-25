package com.example.carbonfootprinttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.carbonfootprinttracker.data.CarbonDatabase
import com.example.carbonfootprinttracker.ui.theme.CarbonFootprintTrackerTheme
import com.example.carbonfootprinttracker.viewmodel.CarbonViewModel
import com.example.carbonfootprinttracker.viewmodel.CarbonViewModelFactory

import java.text.SimpleDateFormat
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


    if (showHistory) {

        HistoryScreen(
            viewModel = carbonViewModel,
            onBack = {
                showHistory = false
            }
        )

        return
    }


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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "🌱 Carbon Footprint Tracker",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        Text(
            text = "Track your daily carbon emissions",
            fontSize = 18.sp
        )

        Spacer(
            modifier = Modifier.height(32.dp)
        )

        Button(
            onClick = onGetStarted
        ) {
            Text("Get Started")
        }
    }
}


/* ---------------- ACTIVITY INPUT SCREEN ---------------- */

@Composable
fun ActivityInputScreen(
    transportationEmission: Double,
    electricityEmission: Double,
    foodEmission: Double,
    otherEmission: Double,

    onTransportationCalculated: (Double) -> Unit,
    onElectricityCalculated: (Double) -> Unit,
    onFoodCalculated: (Double) -> Unit,
    onOtherCalculated: (Double) -> Unit,

    onSaveRecord: () -> Unit,
    onViewHistory: () -> Unit,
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
            }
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
            }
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
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {

        Text(
            text = "Daily Activity",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        Text(
            text = "Enter your daily activities to calculate your carbon footprint.",
            fontSize = 16.sp
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )


        Button(
            onClick = {
                showTransportation = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🚗 Transportation")
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )


        Button(
            onClick = {
                showElectricity = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("⚡ Electricity")
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )


        Button(
            onClick = {
                showFood = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🍽️ Food")
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )


        Button(
            onClick = {
                showOther = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("♻️ Other Activities")
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )


        Button(
            onClick = {
                showResults = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("📊 View Results")
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )


        Button(
            onClick = onViewHistory,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("📋 View History")
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )


        Button(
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
    onCalculated: (Double) -> Unit,
    onBack: () -> Unit
) {

    var selectedVehicle by remember {
        mutableStateOf("Bike")
    }

    var distance by remember {
        mutableStateOf("")
    }

    var bikeEmission by remember {
        mutableStateOf(0.0)
    }

    var carEmission by remember {
        mutableStateOf(0.0)
    }

    var busEmission by remember {
        mutableStateOf(0.0)
    }

    var trainEmission by remember {
        mutableStateOf(0.0)
    }

    var currentEmission by remember {
        mutableStateOf<Double?>(null)
    }

    val vehicleOptions = listOf(
        "Bike",
        "Car",
        "Bus",
        "Train"
    )

    val emissionFactor = when (selectedVehicle) {

        "Bike" -> 0.0540

        "Car" -> 0.130

        "Bus" -> 0.015161

        "Train" -> 0.007837

        else -> 0.0
    }

    val totalTransportationEmission =
        bikeEmission +
                carEmission +
                busEmission +
                trainEmission


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "🚗 Transportation",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Select transportation type",
            fontSize = 18.sp
        )


        vehicleOptions.forEach { vehicle ->

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {

                        selectedVehicle = vehicle
                        distance = ""
                        currentEmission = null
                    }
                    .padding(4.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                RadioButton(
                    selected = selectedVehicle == vehicle,

                    onClick = {

                        selectedVehicle = vehicle
                        distance = ""
                        currentEmission = null
                    }
                )

                Text(
                    text = vehicle,
                    fontSize = 18.sp
                )
            }
        }


        OutlinedTextField(
            value = distance,

            onValueChange = {
                distance = it
            },

            label = {
                Text("Distance travelled (km)")
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),

            modifier = Modifier.fillMaxWidth()
        )


        Spacer(
            modifier = Modifier.height(8.dp)
        )


        Button(
            onClick = {

                val distanceValue =
                    distance.toDoubleOrNull() ?: 0.0

                val calculatedEmission =
                    distanceValue * emissionFactor

                currentEmission = calculatedEmission


                when (selectedVehicle) {

                    "Bike" -> {
                        bikeEmission = calculatedEmission
                    }

                    "Car" -> {
                        carEmission = calculatedEmission
                    }

                    "Bus" -> {
                        busEmission = calculatedEmission
                    }

                    "Train" -> {
                        trainEmission = calculatedEmission
                    }
                }


                val total =
                    bikeEmission +
                            carEmission +
                            busEmission +
                            trainEmission

                onCalculated(total)
            },

            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }


        currentEmission?.let {

            Text(
                text = "$selectedVehicle Emission: %.3f kg CO₂"
                    .format(it),

                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }


        Spacer(
            modifier = Modifier.height(12.dp)
        )


        Text(
            text = "Total Transportation Emission: %.3f kg CO₂"
                .format(totalTransportationEmission),

            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )


        Spacer(
            modifier = Modifier.height(8.dp)
        )


        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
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


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        Text(
            text = "⚡ Electricity",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        Text(
            text = "Enter your electricity consumption."
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )


        OutlinedTextField(
            value = electricity,

            onValueChange = {
                electricity = it
            },

            label = {
                Text("Electricity (kWh)")
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),

            modifier = Modifier.fillMaxWidth()
        )


        Spacer(
            modifier = Modifier.height(24.dp)
        )


        Button(
            onClick = {

                val kwh =
                    electricity.toDoubleOrNull() ?: 0.0

                val calculatedEmission =
                    kwh * 0.82

                emission = calculatedEmission

                onCalculated(calculatedEmission)
            },

            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }


        Spacer(
            modifier = Modifier.height(16.dp)
        )


        emission?.let {

            Text(
                text = "Estimated Emission: %.2f kg CO₂"
                    .format(it),

                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }


        Spacer(
            modifier = Modifier.height(16.dp)
        )


        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("← Back")
        }
    }
}


/* ---------------- FOOD ---------------- */

@Composable
fun FoodScreen(
    onBack: () -> Unit,
    onCalculated: (Double) -> Unit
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


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "🍽️ Food",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Select food item",
            fontSize = 18.sp
        )


        foodOptions.forEach { food ->

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {

                        selectedFood = food
                        quantity = ""
                        emission = null
                    }
                    .padding(4.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                RadioButton(
                    selected = selectedFood == food,

                    onClick = {

                        selectedFood = food
                        quantity = ""
                        emission = null
                    }
                )

                Text(
                    text = food,
                    fontSize = 18.sp
                )
            }
        }


        OutlinedTextField(
            value = quantity,

            onValueChange = {
                quantity = it
            },

            label = {
                Text("Quantity (kg)")
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),

            modifier = Modifier.fillMaxWidth()
        )


        Spacer(
            modifier = Modifier.height(8.dp)
        )


        Button(
            onClick = {

                val quantityValue =
                    quantity.toDoubleOrNull() ?: 0.0

                val calculatedEmission =
                    quantityValue * emissionFactor

                emission = calculatedEmission

                onCalculated(calculatedEmission)
            },

            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }


        emission?.let {

            Text(
                text = "$selectedFood Emission: %.2f kg CO₂e"
                    .format(it),

                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }


        Spacer(
            modifier = Modifier.height(8.dp)
        )


        Text(
            text = "Emission factor: $emissionFactor kg CO₂e/kg",
            fontSize = 14.sp
        )


        Spacer(
            modifier = Modifier.height(8.dp)
        )


        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("← Back")
        }
    }
}


/* ---------------- OTHER ACTIVITIES ---------------- */

@Composable
fun OtherActivitiesScreen(
    onBack: () -> Unit,
    onCalculated: (Double) -> Unit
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

            2.89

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
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "♻️ Other Activities",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )


        Text(
            text = "Select activity",
            fontSize = 18.sp
        )


        activityOptions.forEach { activity ->

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {

                        selectedActivity = activity
                        quantity = ""
                        emission = null
                    }
                    .padding(4.dp),

                verticalAlignment = Alignment.CenterVertically
            ) {

                RadioButton(
                    selected = selectedActivity == activity,

                    onClick = {

                        selectedActivity = activity
                        quantity = ""
                        emission = null
                    }
                )

                Text(
                    text = activity,
                    fontSize = 18.sp
                )
            }
        }


        if (selectedActivity == "Organic Waste") {

            Text(
                text = "Waste treatment method",
                fontSize = 18.sp
            )


            wasteMethods.forEach { method ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {

                            selectedWasteMethod = method
                            emission = null
                        }
                        .padding(4.dp),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    RadioButton(
                        selected = selectedWasteMethod == method,

                        onClick = {

                            selectedWasteMethod = method
                            emission = null
                        }
                    )

                    Text(
                        text = method,
                        fontSize = 18.sp
                    )
                }
            }
        }


        OutlinedTextField(
            value = quantity,

            onValueChange = {
                quantity = it
            },

            label = {

                Text(
                    if (selectedActivity == "LPG")
                        "LPG used (kg)"
                    else
                        "Organic waste (kg)"
                )
            },

            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),

            modifier = Modifier.fillMaxWidth()
        )


        Spacer(
            modifier = Modifier.height(8.dp)
        )


        Button(
            onClick = {

                val quantityValue =
                    quantity.toDoubleOrNull() ?: 0.0

                val calculatedEmission =
                    quantityValue * emissionFactor

                emission = calculatedEmission

                onCalculated(calculatedEmission)
            },

            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }


        emission?.let {

            Text(
                text = "Estimated Emission: %.2f kg CO₂e"
                    .format(it),

                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }


        Text(
            text = "Emission factor: $emissionFactor kg CO₂e/kg",
            fontSize = 14.sp
        )


        Spacer(
            modifier = Modifier.height(8.dp)
        )


        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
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

    val total =
        transportation +
                electricity +
                food +
                other


    val status = when {

        total < 10 -> "Low"

        total < 20 -> "Moderate"

        else -> "High"
    }


    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {

        Text(
            text = "📊 Carbon Footprint Results",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )


        Spacer(
            modifier = Modifier.height(24.dp)
        )


        Text(
            text = "Total Carbon Footprint",
            fontSize = 18.sp
        )


        Text(
            text = "%.2f kg CO₂e".format(total),
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )


        Spacer(
            modifier = Modifier.height(24.dp)
        )


        ResultRow(
            name = "Transportation",
            value = transportation
        )


        ResultRow(
            name = "Electricity",
            value = electricity
        )


        ResultRow(
            name = "Food",
            value = food
        )


        ResultRow(
            name = "Other Activities",
            value = other
        )


        Spacer(
            modifier = Modifier.height(24.dp)
        )


        Text(
            text = "Status: $status",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )


        Spacer(
            modifier = Modifier.height(24.dp)
        )


        Button(
            onClick = onSaveRecord,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("💾 Save Today's Record")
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


/* ---------------- RESULT ROW ---------------- */

@Composable
fun ResultRow(
    name: String,
    value: Double
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {

        Text(
            text = name,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )


        Text(
            text = "%.2f kg CO₂e".format(value),
            fontSize = 16.sp
        )
    }
}
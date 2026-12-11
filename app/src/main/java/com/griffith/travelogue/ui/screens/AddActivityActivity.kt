package com.griffith.travelogue.ui.screens

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.griffith.travelogue.data.TravelogueStore
import com.griffith.travelogue.ui.components.TravelogueButton
import com.griffith.travelogue.ui.components.TravelogueHeader
import com.griffith.travelogue.ui.components.TravelogueTextField
import com.griffith.travelogue.ui.theme.TravelogueSecondaryText
import com.griffith.travelogue.ui.theme.TravelogueTheme
import com.griffith.travelogue.utils.parseDate

// Defines the acceptable year range for activity dates.
private const val MINIMUM_ACTIVITY_YEAR = 1900
private const val MAXIMUM_ACTIVITY_YEAR = 2100

// Formats numeric input into DD/MM/YYYY.
// Example: 12112026 becomes 12/11/2026.
private fun formatActivityDateInput(input: String): String {

    val digits = input
        .filter { it.isDigit() }
        .take(8)

    return when {
        digits.length <= 2 -> digits

        digits.length <= 4 -> {
            "${digits.take(2)}/${digits.drop(2)}"
        }

        else -> {
            "${digits.take(2)}/" +
                    "${digits.substring(2, 4)}/" +
                    digits.drop(4)
        }
    }
}

// Formats numeric input into HH:mm.
// Example: 0930 becomes 09:30.
private fun formatActivityTimeInput(input: String): String {

    val digits = input
        .filter { it.isDigit() }
        .take(4)

    return when {
        digits.length <= 2 -> digits

        else -> {
            "${digits.take(2)}:${digits.drop(2)}"
        }
    }
}

// Validates time using the 24-hour format (HH:mm).
private fun isValidActivityTime(time: String): Boolean {

    if (!Regex("""\d{2}:\d{2}""").matches(time)) {
        return false
    }

    val parts = time.split(":")

    val hours = parts[0].toIntOrNull() ?: return false
    val minutes = parts[1].toIntOrNull() ?: return false

    return hours in 0..23 && minutes in 0..59
}

class AddActivityActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Receives the trip date range from ItineraryActivity.
        val tripStartDate = intent.getStringExtra("tripStartDate") ?: ""
        val tripEndDate = intent.getStringExtra("tripEndDate") ?: ""

        // Receives the unique ID of the current trip.
        val tripId = intent.getLongExtra("tripId", 0L)

        setContent {
            TravelogueTheme {
                AddActivityScreen(
                    tripId = tripId,
                    tripStartDate = tripStartDate,
                    tripEndDate = tripEndDate
                )
            }
        }
    }
}

@Composable
fun AddActivityScreen(
    tripId: Long = 0L,
    tripStartDate: String = "",
    tripEndDate: String = ""
) {

    val activity = LocalActivity.current

    // Retrieves the cities associated with the current trip.
    val availableCities = TravelogueStore.citiesForTrip(tripId)

    // Stores the city selected for the new activity.
    var selectedCityId by remember(tripId) {
        mutableStateOf<Long?>(null)
    }

    // Retrieves the selected city from the available destinations.
    val selectedCity = availableCities.firstOrNull {
        it.id == selectedCityId
    }

    // Controls whether the city dropdown is expanded.
    var cityDropdownExpanded by remember {
        mutableStateOf(false)
    }

    // App colours used to keep the form consistent with the other screens.
    val backgroundColor = MaterialTheme.colorScheme.background
    val secondaryTextColor = TravelogueSecondaryText

    // Stores the values entered by the user in the activity form.
    var activityTitle by remember { mutableStateOf("") }
    var activityDate by remember { mutableStateOf("") }
    var activityTime by remember { mutableStateOf("") }
    var activityNotes by remember { mutableStateOf("") }

    // Validates the activity date before allowing the activity to be saved.
    val activityDateIsComplete =
        activityDate.length == 10

    val activityDateParsed =
        parseDate(activityDate)

    val activityDateIsValid =
        activityDateIsComplete &&
                activityDateParsed != null

    // Parses the trip date range.
    val tripStartParsed = parseDate(tripStartDate)
    val tripEndParsed = parseDate(tripEndDate)

    // Checks whether the activity date is within the trip period.
    val activityDateIsWithinTrip =
        activityDateParsed != null &&
                tripStartParsed != null &&
                tripEndParsed != null &&
                !activityDateParsed.before(tripStartParsed) &&
                !activityDateParsed.after(tripEndParsed)

    // Checks whether the activity date fits the selected city's stay.
    val cityStartParsed = selectedCity?.startDate?.let {
        parseDate(it)
    }

    val cityEndParsed = selectedCity?.endDate?.let {
        parseDate(it)
    }

    // Cities without specific dates use the overall trip period.
    val activityDateIsWithinCity = when {
        selectedCity == null -> false

        selectedCity.startDate.isBlank() &&
                selectedCity.endDate.isBlank() -> activityDateIsWithinTrip

        activityDateParsed == null ||
                cityStartParsed == null ||
                cityEndParsed == null -> false

        else ->
            !activityDateParsed.before(cityStartParsed) &&
                    !activityDateParsed.after(cityEndParsed)
    }

    // Shows an error when the activity date is invalid,
    // outside the trip period or outside the selected city's stay.
    val activityDateHasError =
        activityDateIsComplete &&
                (
                        !activityDateIsValid ||
                                !activityDateIsWithinTrip ||
                                (selectedCity != null && !activityDateIsWithinCity)
                        )

    val activityTimeIsComplete =
        activityTime.length == 5

    val activityTimeIsValid =
        isValidActivityTime(activityTime)

    val activityTimeHasError =
        activityTimeIsComplete && !activityTimeIsValid

    // Enables saving only when the activity respects
    // both the trip dates and the selected city's dates.
    val canAddActivity =
        activityTitle.isNotBlank() &&
                selectedCity != null &&
                activityDateIsValid &&
                activityDateIsWithinTrip &&
                activityDateIsWithinCity &&
                activityTimeIsValid

    // Main scrollable layout for the Add Activity screen.
    Column(modifier = Modifier.fillMaxSize()
        .background(backgroundColor)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(start = 24.dp, top = 56.dp, end = 24.dp, bottom = 32.dp)
    ){
        // Header with back navigation.
        TravelogueHeader(
            title = "ADD ACTIVITY",
            onBackClick = {
                activity?.finish()
            }
        )

        Text(text = "Add something to your travel schedule.",
            color = secondaryTextColor,
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        TravelogueTextField(
            value = activityTitle,
            onValueChange = { activityTitle = it },
            label = "Activity",
            placeholder = "e.g. Visit Tokyo Tower"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Allows the user to select a destination for the activity.
        @OptIn(ExperimentalMaterial3Api::class)
        ExposedDropdownMenuBox(
            expanded = cityDropdownExpanded,
            onExpandedChange = {
                cityDropdownExpanded = it
            }
        ) {
            OutlinedTextField(
                value = selectedCity?.name ?: "",
                onValueChange = {},
                readOnly = true,
                label = {
                    Text("City")
                },
                placeholder = {
                    Text("Select a city")
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = cityDropdownExpanded
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = cityDropdownExpanded,
                onDismissRequest = {
                    cityDropdownExpanded = false
                }
            ) {
                availableCities.forEach { travelCity ->

                    DropdownMenuItem(
                        text = {
                            Text(travelCity.name)
                        },
                        onClick = {
                            selectedCityId = travelCity.id
                            cityDropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Date input automatically adds "/" and validates the entered date.
        TravelogueTextField(
            value = activityDate,
            onValueChange = {
                activityDate = formatActivityDateInput(it)
            },
            label = "Date",
            placeholder = "DD/MM/YYYY",
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = activityDateHasError,
            supportingText = when {
                activityDateIsComplete && !activityDateIsValid -> {
                    "Enter a valid date between $MINIMUM_ACTIVITY_YEAR and $MAXIMUM_ACTIVITY_YEAR."
                }

                activityDateIsComplete && !activityDateIsWithinTrip -> {
                    "Activity date must be between $tripStartDate and $tripEndDate."
                }

                activityDateIsComplete &&
                        selectedCity != null &&
                        !activityDateIsWithinCity -> {

                    "Activity date must be within ${selectedCity.name}'s stay: " +
                            "${selectedCity.startDate} - ${selectedCity.endDate}."
                }

                else -> {
                    "Type only the numbers. The slashes are added automatically."
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Time input automatically adds ":".
        TravelogueTextField(
            value = activityTime,
            onValueChange = {
                activityTime = formatActivityTimeInput(it)
            },
            label = "Time",
            placeholder = "e.g. 09:00",
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = activityTimeHasError,
            supportingText = if (activityTimeHasError) {
                "Enter a valid time between 00:00 and 23:59."
            } else {
                "Type only the numbers. The colon is added automatically."
            }        )

        Spacer(modifier = Modifier.height(16.dp))

        TravelogueTextField(
            value = activityNotes,
            onValueChange = { activityNotes = it },
            label = "Notes (optional)",
            placeholder = "e.g. Tickets already booked",
            singleLine = false,
            minLines = 3,
            maxLines = 5,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Returns the completed activity data to ItineraryActivity.
        TravelogueButton(
            text = "ADD TO ITINERARY",
            enabled = canAddActivity,
            onClick = {

                // Packages the activity data and selected destination.
                val resultIntent = Intent().apply {
                    putExtra("activityTitle", activityTitle.trim())
                    putExtra("activityDate", activityDate)
                    putExtra("activityTime", activityTime)
                    putExtra("activityNotes", activityNotes.trim())

                    // Sends the selected city's information.
                    putExtra("activityCityId", selectedCity?.id)
                    putExtra("activityCity", selectedCity?.name)
                    putExtra("activityCountry", selectedCity?.country)
                }

                // Sends the activity back to the previous screen.
                activity?.setResult(
                    Activity.RESULT_OK,
                    resultIntent
                )

                activity?.finish()
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Activity details can be edited later.",
            color = secondaryTextColor,
            fontSize = 13.sp,
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddActivityScreenPreview(){
    TravelogueTheme{
        AddActivityScreen()
    }
}

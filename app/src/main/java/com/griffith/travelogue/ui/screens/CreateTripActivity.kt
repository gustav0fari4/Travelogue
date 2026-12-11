package com.griffith.travelogue.ui.screens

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
import androidx.compose.material3.MaterialTheme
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
import com.griffith.travelogue.data.TravelCity
import com.griffith.travelogue.data.TravelTrip
import com.griffith.travelogue.data.TravelogueStore
import com.griffith.travelogue.ui.components.TravelogueButton
import com.griffith.travelogue.ui.components.TravelogueHeader
import com.griffith.travelogue.ui.components.TravelogueTextField
import com.griffith.travelogue.ui.theme.TravelogueSecondaryText
import com.griffith.travelogue.ui.theme.TravelogueTheme
import com.griffith.travelogue.utils.formatDateInput
import com.griffith.travelogue.utils.parseDate

// Defines the accepted year range for trip dates.
private const val MINIMUM_TRIP_YEAR = 1900
private const val MAXIMUM_TRIP_YEAR = 2100

class  CreateTripActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Receives the trip ID when opening the screen in Edit Mode.
        val editingTripId = if (intent.hasExtra("editingTripId")) {
            intent.getLongExtra("editingTripId", 0L)
        } else {
            null
        }

        setContent {
            TravelogueTheme {
                CreateTripScreen(
                    editingTripId = editingTripId
                )
            }
        }
    }
}

@Composable
fun CreateTripScreen(
    editingTripId: Long? = null
) {

    val activity = LocalActivity.current

    // Determines whether the screen is creating or editing a trip.
    val isEditMode = editingTripId != null

    // Retrieves the existing trip when editing.
    val existingTrip = TravelogueStore.trips.firstOrNull {
        it.id == editingTripId
    }

    // App colours used to keep the form consistent with the other screens.
    val backgroundColor = MaterialTheme.colorScheme.background
    val secondaryTextColor = TravelogueSecondaryText

    // Stores the form values.
// When editing, fields are initialized with existing trip data.
// When creating, fields start empty.

    var tripName by remember(editingTripId) {
        mutableStateOf(existingTrip?.name ?: "")
    }

    var country by remember(editingTripId) {
        mutableStateOf(existingTrip?.country ?: "")
    }

    var city by remember(editingTripId) {
        mutableStateOf(existingTrip?.city ?: "")
    }

    var startDate by remember(editingTripId) {
        mutableStateOf(existingTrip?.startDate ?: "")
    }

    var endDate by remember(editingTripId) {
        mutableStateOf(existingTrip?.endDate ?: "")
    }

    var notes by remember(editingTripId) {
        mutableStateOf(existingTrip?.notes ?: "")
    }

    // Stores validation feedback when updating a trip fails.
    var editErrorMessage by remember {
        mutableStateOf("")
    }

    // Parses and validates both travel dates.
    // The trip cannot be created with invalid dates
    // or when the end date is before the start date.
    val startDateParsed = parseDate(startDate)
    val endDateParsed = parseDate(endDate)

    val startDateIsComplete =
        startDate.length == 10

    val endDateIsComplete =
        endDate.length == 10

    val startDateIsValid =
        startDateIsComplete &&
                startDateParsed != null

    val endDateIsValid =
        endDateIsComplete &&
                endDateParsed != null

    val endDateIsBeforeStartDate =
        startDateParsed != null &&
                endDateParsed != null &&
                endDateParsed.before(startDateParsed)

    // Controls when validation feedback is displayed to the user.
    val startDateHasError =
        startDateIsComplete &&
                !startDateIsValid

    val endDateHasError =
        endDateIsComplete &&
                (
                        !endDateIsValid ||
                                endDateIsBeforeStartDate
                        )

    val dateRangeIsValid =
        startDateIsValid &&
                endDateIsValid &&
                !endDateIsBeforeStartDate

    // Enables trip creation only when all required fields
    // and the complete travel date range are valid.
    val canCreateTrip = tripName.isNotBlank() &&
            country.isNotBlank() &&
            city.isNotBlank() &&
            dateRangeIsValid

    // Main scrollable layout for the Create Trip screen.
    Column(
        modifier = Modifier.fillMaxSize()
            .background(backgroundColor)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 24.dp, top = 56.dp, end = 24.dp, bottom = 32.dp)
    ){
        // Header with back navigation.
        TravelogueHeader(
            title = if (isEditMode) "EDIT TRIP" else "CREATE TRIP",
            onBackClick = {
                activity?.finish()
            }
        )

        Text(
            text = if (isEditMode) {
                "Update your trip details."
            } else {
                "Let's plan your next adventure."
            },
            color = secondaryTextColor,
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        TravelogueTextField(
            value = tripName,
            onValueChange = { tripName = it },
            label = "Trip Name",
            placeholder = "e.g. Japan Holiday"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TravelogueTextField(
            value = country,
            onValueChange = { country = it },
            label = "Country",
            placeholder = "e.g. Japan"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TravelogueTextField(
            value = city,
            onValueChange = { city = it },
            label = "City",
            placeholder = "e.g. Tokyo"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Start date input automatically adds "/" and shows
        // an error when a complete but invalid date is entered.
        TravelogueTextField(
            value = startDate,
            onValueChange = {
                startDate = formatDateInput(it)
            },
            label = "Start Date",
            placeholder = "DD/MM/YYYY",
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = startDateHasError,
            supportingText = if (startDateHasError) {
                "Enter a valid date between $MINIMUM_TRIP_YEAR and $MAXIMUM_TRIP_YEAR."
            } else {
                "Type only the numbers. The slashes are added automatically."
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // End date also checks that it is not before the trip start date.
        TravelogueTextField(
            value = endDate,
            onValueChange = {
                endDate = formatDateInput(it)
            },
            label = "End Date",
            placeholder = "DD/MM/YYYY",
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = endDateHasError,
            supportingText = when {
                endDateIsComplete && !endDateIsValid -> {
                    "Enter a valid date between $MINIMUM_TRIP_YEAR and $MAXIMUM_TRIP_YEAR."
                }

                endDateIsBeforeStartDate -> {
                    "End date cannot be before start date."
                }

                else -> {
                    "Type only the numbers. The slashes are added automatically."
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        TravelogueTextField(
            value = notes,
            onValueChange = { notes = it },
            label = "Notes (optional)",
            placeholder = "Add anything you want to remember...",
            singleLine = false,
            minLines = 3,
            maxLines = 5,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Creates the trip and opens the dashboard.
        TravelogueButton(
            text = if (isEditMode) "SAVE CHANGES" else "CREATE TRIP",
            enabled = canCreateTrip,
            onClick = {

                // Updates the existing trip when editing.
                if (isEditMode) {

                    val tripToEdit = existingTrip ?: return@TravelogueButton

                    val updatedTrip = tripToEdit.copy(
                        name = tripName.trim(),
                        country = country.trim(),
                        city = city.trim(),
                        startDate = startDate.trim(),
                        endDate = endDate.trim(),
                        notes = notes.trim()
                    )

                    val tripUpdated = TravelogueStore.updateTrip(updatedTrip)

                    if (tripUpdated) {
                        editErrorMessage = ""
                        activity?.finish()
                    } else {
                        editErrorMessage =
                            "Unable to save changes. Check that the primary city " +
                                    "is not duplicated and that all existing city dates " +
                                    "and itinerary activities fit within the updated trip dates."
                    }

                    return@TravelogueButton
                }

                // Creates the trip with a unique ID.
                val newTrip = TravelTrip(
                    name = tripName.trim(),
                    country = country.trim(),
                    city = city.trim(),
                    startDate = startDate.trim(),
                    endDate = endDate.trim(),
                    notes = notes.trim()
                )

                // Saves the trip.
                TravelogueStore.addTrip(newTrip)

                // Registers the initial city of the trip.
                TravelogueStore.addCity(
                    TravelCity(
                        tripId = newTrip.id,
                        name = city.trim(),
                        country = country.trim()
                    )
                )

                // Packages the trip information for the dashboard screen.
                val intent = Intent(
                    activity,
                    TripDashboardActivity::class.java
                ).apply {
                    putExtra("tripId", newTrip.id)
                    putExtra("tripName", tripName.trim())
                    putExtra("country", country.trim())
                    putExtra("city", city.trim())
                    putExtra("startDate", startDate.trim())
                    putExtra("endDate", endDate.trim())
                    putExtra("notes", notes.trim())
                }

                activity?.startActivity(intent)
            }
        )

        // Displays validation feedback when editing fails.
        if (isEditMode && editErrorMessage.isNotBlank()) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = editErrorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isEditMode) {
                "Your changes will update the existing trip."
            } else {
                "Trip details can be edited later."
            },
            color = secondaryTextColor,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CreateTripScreenPreview(){

    TravelogueTheme{
        CreateTripScreen()
    }
}
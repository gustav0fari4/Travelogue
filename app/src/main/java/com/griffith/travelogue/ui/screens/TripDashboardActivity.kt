package com.griffith.travelogue.ui.screens

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.griffith.travelogue.MainActivity
import com.griffith.travelogue.data.TravelCity
import com.griffith.travelogue.data.TravelogueStore
import com.griffith.travelogue.ui.components.TravelogueButton
import com.griffith.travelogue.ui.components.TravelogueDashboardCard
import com.griffith.travelogue.ui.components.TravelogueHeader
import com.griffith.travelogue.ui.components.TravelogueTextField
import com.griffith.travelogue.ui.theme.TravelogueSecondaryText
import com.griffith.travelogue.ui.theme.TravelogueTheme
import com.griffith.travelogue.utils.formatDateInput
import com.griffith.travelogue.utils.parseDate
import kotlin.jvm.java

class TripDashboardActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Receives the unique ID of the current trip.
        val tripId = intent.getLongExtra("tripId", 0L)
        // Receives the trip information created in CreateTripActivity.
        val tripName = intent.getStringExtra("tripName") ?: ""
        val country = intent.getStringExtra("country") ?: ""
        val city = intent.getStringExtra("city") ?: ""
        val startDate = intent.getStringExtra("startDate") ?: ""
        val endDate = intent.getStringExtra("endDate") ?: ""
        val notes = intent.getStringExtra("notes") ?: ""

        setContent {
            TravelogueTheme {
                TripDashboardScreen(
                    tripId = tripId,
                    tripName = tripName,
                    country = country,
                    city = city,
                    startDate = startDate,
                    endDate = endDate,
                    notes = notes
                )
            }
        }
    }
}

// Displays the main dashboard for the current trip
// and provides navigation to Itinerary and Places.
@Composable
fun TripDashboardScreen(
    tripId: Long,
    tripName: String,
    country: String,
    city: String,
    startDate: String,
    endDate: String,
    notes: String
) {
    val activity = LocalActivity.current

    // Retrieves the latest trip information from the shared store.
    val currentTrip = TravelogueStore.trips.firstOrNull {
        it.id == tripId
    }

    // Uses the latest saved values when available.
    val currentTripName = currentTrip?.name ?: tripName
    val currentCountry = currentTrip?.country ?: country
    val currentCity = currentTrip?.city ?: city
    val currentStartDate = currentTrip?.startDate ?: startDate
    val currentEndDate = currentTrip?.endDate ?: endDate
    val currentNotes = currentTrip?.notes ?: notes

    // Controls the visibility of the trip deletion confirmation.
    var showDeleteTripDialog by remember {
        mutableStateOf(false)
    }

    // Shared colours keep the dashboard consistent
    // with the rest of the Travelogue interface.
    val backgroundColor = MaterialTheme.colorScheme.background
    val titleColor = MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = TravelogueSecondaryText

    // Retrieves the cities associated with the current trip.
    val tripCities = TravelogueStore.citiesForTrip(tripId)

    // Controls the visibility of the Add City form.
    var showAddCityForm by remember {
        mutableStateOf(false)
    }

    // Stores the ID of the city currently being edited.
    // Null means the form is creating a new city.
    var editingCityId by remember {
        mutableStateOf<Long?>(null)
    }

    // Stores the city selected for deletion.
    // Null means no deletion confirmation is open.
    var cityPendingDeletion by remember {
        mutableStateOf<TravelCity?>(null)
    }

    // Stores feedback when a city cannot be deleted.
    var cityDeletionError by remember {
        mutableStateOf("")
    }

    // Stores the name of the new city.
    var newCityName by remember {
        mutableStateOf("")
    }

    // Stores the validation message for duplicate cities.
    var cityErrorMessage by remember {
        mutableStateOf("")
    }

    // Stores the arrival date for the new city.
    var newCityStartDate by remember {
        mutableStateOf("")
    }

    // Stores the departure date for the new city.
    var newCityEndDate by remember {
        mutableStateOf("")
    }

    // Parses the overall trip dates.
    val tripStartParsed = parseDate(currentStartDate)
    val tripEndParsed = parseDate(currentEndDate)

    // Parses the new city dates.
    val cityStartParsed = parseDate(newCityStartDate)
    val cityEndParsed = parseDate(newCityEndDate)

    // Dates are optional, but must be provided together.
    val cityDatesAreEmpty =
        newCityStartDate.isBlank() && newCityEndDate.isBlank()

    val cityDatesAreComplete =
        newCityStartDate.isNotBlank() && newCityEndDate.isNotBlank()

    // Checks that both dates are valid and within the trip period.
    val cityDateRangeIsValid =
        cityStartParsed != null &&
                cityEndParsed != null &&
                tripStartParsed != null &&
                tripEndParsed != null &&
                !cityEndParsed.before(cityStartParsed) &&
                !cityStartParsed.before(tripStartParsed) &&
                !cityEndParsed.after(tripEndParsed)

    // Enables saving when dates are empty or form a valid range.
    val canSaveCity =
        newCityName.isNotBlank() &&
                (
                        cityDatesAreEmpty ||
                                (cityDatesAreComplete && cityDateRangeIsValid)
                        )

    // Main scrollable layout for the Trip Dashboard.
    Column(modifier = Modifier.fillMaxSize()
        .background(backgroundColor)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(start = 24.dp, top = 56.dp, end = 24.dp, bottom = 32.dp)) {
        // Header with back navigation.
        TravelogueHeader(
            title = "TRIP DASHBOARD",
            onBackClick = {
                activity?.finish()
            }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Displays the main information for the current trip.
        // Trip Name
        Text(text = currentTripName.uppercase(),
            color = titleColor,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(6.dp))

        // Destination
        Text(text = "$currentCity, $currentCountry",
            color = secondaryTextColor,
            fontSize = 17.sp)

        Spacer(modifier = Modifier.height(4.dp))

        // Travel dates
        Text(text = "$currentStartDate - $currentEndDate",
            color = secondaryTextColor,
            fontSize = 15.sp)

        Spacer(modifier = Modifier.height(32.dp))

        // Displays all destinations associated with the current trip.
        Text(
            text = "DESTINATIONS",
            color = titleColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        tripCities.forEach { travelCity ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📍 ${travelCity.name}",
                    color = secondaryTextColor,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    // The primary city can only be edited through Edit Trip.
                    enabled = !travelCity.name.equals(
                        currentCity,
                        ignoreCase = true
                    ),
                    onClick = {
                        // Loads the selected city into the form.
                        editingCityId = travelCity.id
                        newCityName = travelCity.name
                        newCityStartDate = travelCity.startDate
                        newCityEndDate = travelCity.endDate

                        cityErrorMessage = ""
                        showAddCityForm = true
                    }
                ) {
                    Text(
                        text = "EDIT",
                        color = if (travelCity.name.equals(
                                currentCity,
                                ignoreCase = true
                            )) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }

                // Prevents deleting the trip's primary city.
                TextButton(
                    enabled = !travelCity.name.equals(
                        currentCity,
                        ignoreCase = true
                    ),
                    onClick = {
                        cityPendingDeletion = travelCity
                    }
                ) {
                    Text(
                        text = "DELETE",
                        color = if (travelCity.name.equals(currentCity, ignoreCase = true)) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            }

                // Displays the city dates when available.
            if (
                travelCity.startDate.isNotBlank() &&
                travelCity.endDate.isNotBlank()
            ) {
                Text(
                    text = "${travelCity.startDate} - ${travelCity.endDate}",
                    color = secondaryTextColor,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 24.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        // Shows or hides the Add City form.
        TravelogueButton(
            text = if (showAddCityForm) "CANCEL" else "+ ADD CITY",
            onClick = {
                showAddCityForm = !showAddCityForm

                // Clears all fields when opening or cancelling.
                newCityName = ""
                newCityStartDate = ""
                newCityEndDate = ""
                editingCityId = null
                cityErrorMessage = ""
            }
        )

        if (showAddCityForm) {

            Spacer(modifier = Modifier.height(16.dp))

            TravelogueTextField(
                value = newCityName,
                onValueChange = {
                    newCityName = it
                    cityErrorMessage = ""
                },
                label = "City",
                placeholder = "e.g. Kyoto"
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Optional arrival date for the city.
            TravelogueTextField(
                value = newCityStartDate,
                onValueChange = {
                    newCityStartDate = formatDateInput(it)
                },
                label = "Arrival Date (optional)",
                placeholder = "DD/MM/YYYY",
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Optional departure date for the city.
            TravelogueTextField(
                value = newCityEndDate,
                onValueChange = {
                    newCityEndDate = formatDateInput(it)
                },
                label = "Departure Date (optional)",
                placeholder = "DD/MM/YYYY",
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            TravelogueButton(
                text = if (editingCityId != null) "SAVE CHANGES" else "SAVE CITY",
                enabled = canSaveCity,
                onClick = {

                    val citySaved = if (editingCityId != null) {

                        // Updates the existing city without creating a duplicate.
                        TravelogueStore.updateCity(
                            TravelCity(
                                id = editingCityId!!,
                                tripId = tripId,
                                name = newCityName.trim(),
                                country = currentCountry,
                                startDate = newCityStartDate,
                                endDate = newCityEndDate
                            )
                        )

                    } else {

                        // Adds a new city.
                        TravelogueStore.addCity(
                            TravelCity(
                                tripId = tripId,
                                name = newCityName.trim(),
                                country = currentCountry,
                                startDate = newCityStartDate,
                                endDate = newCityEndDate
                            )
                        )
                    }

                    if (citySaved) {

                        // Clears the form after saving.
                        newCityName = ""
                        newCityStartDate = ""
                        newCityEndDate = ""
                        editingCityId = null
                        cityErrorMessage = ""
                        showAddCityForm = false

                    } else {
                        cityErrorMessage =
                            "Unable to save city. Check that the city name is not duplicated " +
                                    "and that all existing activities fit within the selected dates."
                    }
                }
            )

            if (cityErrorMessage.isNotBlank()) {

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = cityErrorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }

        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(text = "YOUR TRIP",
            color = titleColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        // Card for accessing the trip itinerary.
        TravelogueDashboardCard(
            title = "ITINERARY",
            description = "Plan your activities and daily schedule.",
            buttonText = "OPEN ITINERARY",
            onClick = {

                // Passes the current trip information to ItineraryActivity.
                val intent = Intent(
                    activity,
                    ItineraryActivity::class.java
                ).apply {
                    putExtra("tripId", tripId)
                    putExtra("tripName", currentTripName)
                    putExtra("city", currentCity)
                    putExtra("country", currentCountry)
                    putExtra("startDate", currentStartDate)
                    putExtra("endDate", currentEndDate)
                }

                activity?.startActivity(intent)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Card for accessing places associated with the trip.
        TravelogueDashboardCard(
            title = "PLACES",
            description = "Keep track of the places you want to visit.",
            buttonText = "OPEN PLACES",
            onClick = {

                // Passes the trip information to PlacesActivity.
                val intent = Intent(
                    activity,
                    PlacesActivity::class.java
                ).apply {
                    putExtra("tripId", tripId)
                    putExtra("tripName", currentTripName)
                    putExtra("city", currentCity)
                    putExtra("country", currentCountry)
                }

                activity?.startActivity(intent)
            }
        )

        // Displays trip notes only when the user provided them.
        if (currentNotes.isNotBlank()) {

            Spacer(modifier = Modifier.height(32.dp))

            Text(text = "TRIP NOTES",
                color = titleColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {

                Text(
                    text = currentNotes,
                    color = secondaryTextColor,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
        // Space between Trip Notes and the Home button.
        Spacer(modifier = Modifier.height(24.dp))

        // Opens the Create Trip screen in Edit Mode.
        TravelogueButton(
            text = "EDIT TRIP",
            onClick = {

                val intent = Intent(
                    activity,
                    CreateTripActivity::class.java
                ).apply {
                    putExtra("editingTripId", tripId)
                }

                activity?.startActivity(intent)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Returns directly to the Home screen.
        TravelogueButton(
            text = "BACK TO HOME",
            onClick = {
                val intent = Intent(
                    activity,
                    MainActivity::class.java
                ).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                }

                activity?.startActivity(intent)
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Opens a confirmation dialog before deleting the trip.
        TravelogueButton(
            text = "DELETE TRIP",
            onClick = {
                showDeleteTripDialog = true
            }
        )

        // Confirms the deletion of the current trip.
        if (showDeleteTripDialog) {

            AlertDialog(
                onDismissRequest = {
                    showDeleteTripDialog = false
                },
                title = {
                    Text("Delete Trip")
                },
                text = {
                    Text(
                        "Are you sure you want to delete $currentTripName? " +
                                "All associated cities, activities and places " +
                                "will also be deleted. This action cannot be undone."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {

                            val tripDeleted = TravelogueStore.deleteTrip(tripId)

                            if (tripDeleted) {

                                // Returns to Home after deleting the trip.
                                val intent = Intent(
                                    activity,
                                    MainActivity::class.java
                                ).apply {
                                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                            Intent.FLAG_ACTIVITY_SINGLE_TOP
                                }

                                activity?.startActivity(intent)
                                activity?.finish()
                            }

                            showDeleteTripDialog = false
                        }
                    ) {
                        Text(
                            text = "DELETE",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteTripDialog = false
                        }
                    ) {
                        Text("CANCEL")
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card for accessing the trip map.
        TravelogueDashboardCard(
            title = "TRIP MAP",
            description = "Explore all your saved places on a map.",
            buttonText = "OPEN MAP",
            onClick = {

                // Opens the map for the selected trip.
                val intent = Intent(
                    activity,
                    TripMapActivity::class.java
                ).apply {
                    putExtra("tripId", tripId)
                    putExtra("tripName", currentTripName)
                }

                activity?.startActivity(intent)
            }
        )

        // Displays feedback when city deletion is rejected.
        if (cityDeletionError.isNotBlank()) {

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = cityDeletionError,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }

        // Displays an error dialog when city deletion is rejected.
        if (cityDeletionError.isNotBlank()) {

            AlertDialog(
                onDismissRequest = {
                    cityDeletionError = ""
                },
                title = {
                    Text("Unable to Delete City")
                },
                text = {
                    Text(cityDeletionError)
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            cityDeletionError = ""
                        }
                    ) {
                        Text("OK")
                    }
                }
            )
        }

        // Shows a confirmation dialog before deleting a city.
        cityPendingDeletion?.let { selectedCity ->

            AlertDialog(
                onDismissRequest = {
                    cityPendingDeletion = null
                },
                title = {
                    Text("Delete City")
                },
                text = {
                    Text(
                        "Are you sure you want to delete ${selectedCity.name}? " +
                                "This action cannot be undone."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {

                            val cityDeleted = TravelogueStore.deleteCity(selectedCity.id)

                            if (cityDeleted) {
                                cityDeletionError = ""
                            } else {
                                cityDeletionError =
                                    "This city cannot be deleted because it has " +
                                            "associated activities or places."
                            }

                            // Closes the confirmation dialog.
                            cityPendingDeletion = null
                        }
                    ) {
                        Text(
                            text = "DELETE",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            cityPendingDeletion = null
                        }
                    ) {
                        Text("CANCEL")
                    }
                }
            )
        }

    }
}

@Preview(showBackground = true)
@Composable
fun TripDashboardScreenPreview(){

    TravelogueTheme{
        TripDashboardScreen(
            tripId = 1L,
            tripName = "Japan Holiday",
            country = "Japan",
            city = "Tokyo",
            startDate = "11/11/2023",
            endDate = "26/11/2023",
            notes = "First trip to Japan."
        )
    }
}

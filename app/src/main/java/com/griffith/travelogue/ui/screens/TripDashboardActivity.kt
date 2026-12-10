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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.griffith.travelogue.MainActivity
import com.griffith.travelogue.data.TravelogueStore
import com.griffith.travelogue.ui.components.TravelogueButton
import com.griffith.travelogue.ui.components.TravelogueDashboardCard
import com.griffith.travelogue.ui.components.TravelogueHeader
import com.griffith.travelogue.ui.theme.TravelogueSecondaryText
import com.griffith.travelogue.ui.theme.TravelogueTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.griffith.travelogue.data.TravelCity
import com.griffith.travelogue.ui.components.TravelogueTextField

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

    // Stores the name of the new city.
    var newCityName by remember {
        mutableStateOf("")
    }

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
        Text(text = tripName.uppercase(),
            color = titleColor,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(6.dp))

        // Destination
        Text(text = "$city, $country",
            color = secondaryTextColor,
            fontSize = 17.sp)

        Spacer(modifier = Modifier.height(4.dp))

        // Travel dates
        Text(text = "$startDate - $endDate",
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

            Text(
                text = "📍 ${travelCity.name}",
                color = secondaryTextColor,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Shows or hides the Add City form.
        TravelogueButton(
            text = if (showAddCityForm) "CANCEL" else "+ ADD CITY",
            onClick = {
                showAddCityForm = !showAddCityForm
                newCityName = ""
            }
        )

        if (showAddCityForm) {

            Spacer(modifier = Modifier.height(16.dp))

            TravelogueTextField(
                value = newCityName,
                onValueChange = { newCityName = it },
                label = "City",
                placeholder = "e.g. Kyoto"
            )

            Spacer(modifier = Modifier.height(12.dp))

            TravelogueButton(
                text = "SAVE CITY",
                enabled = newCityName.isNotBlank(),
                onClick = {
                    TravelogueStore.addCity(
                        TravelCity(
                            tripId = tripId,
                            name = newCityName.trim(),
                            country = country
                        )
                    )

                    newCityName = ""
                    showAddCityForm = false
                }
            )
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
                    putExtra("tripName", tripName)
                    putExtra("city", city)
                    putExtra("country", country)
                    putExtra("startDate", startDate)
                    putExtra("endDate", endDate)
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
                    putExtra("tripName", tripName)
                    putExtra("city", city)
                    putExtra("country", country)
                }

                activity?.startActivity(intent)
            }
        )

        // Displays trip notes only when the user provided them.
        if (notes.isNotBlank()){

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
                    text = notes,
                    color = secondaryTextColor,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
        // Space between Trip Notes and the Home button.
        Spacer(modifier = Modifier.height(24.dp))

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

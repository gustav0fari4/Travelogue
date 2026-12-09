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
import com.griffith.travelogue.ui.components.TravelogueDashboardCard
import com.griffith.travelogue.ui.components.TravelogueHeader
import com.griffith.travelogue.ui.theme.TravelogueSecondaryText
import com.griffith.travelogue.ui.theme.TravelogueTheme

class TripDashboardActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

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
    }
}

@Preview(showBackground = true)
@Composable
fun TripDashboardScreenPreview(){

    TravelogueTheme{
        TripDashboardScreen(
            tripName = "Japan Holiday",
            country = "Japan",
            city = "Tokyo",
            startDate = "11/11/2023",
            endDate = "26/11/2023",
            notes = "First trip to Japan."
        )
    }
}

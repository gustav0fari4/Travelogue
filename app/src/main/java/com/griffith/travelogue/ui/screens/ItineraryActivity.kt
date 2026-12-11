package com.griffith.travelogue.ui.screens

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.griffith.travelogue.data.ActivityStatus
import com.griffith.travelogue.data.TravelActivity
import com.griffith.travelogue.data.TravelogueStore
import com.griffith.travelogue.ui.components.TravelogueButton
import com.griffith.travelogue.ui.components.TravelogueHeader
import com.griffith.travelogue.ui.theme.TravelogueSecondaryText
import com.griffith.travelogue.ui.theme.TravelogueTheme
import com.griffith.travelogue.ui.theme.TravelogueVisitedGreen

class ItineraryActivity : ComponentActivity(){

    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Receives the unique ID of the current trip.
        val tripId = intent.getLongExtra("tripId", 0L)
        // Receives the current trip information from TripDashboardActivity.
        val tripName = intent.getStringExtra("tripName") ?: ""
        val city = intent.getStringExtra("city") ?: ""
        val country = intent.getStringExtra("country") ?: ""
        val startDate = intent.getStringExtra("startDate") ?: ""
        val endDate = intent.getStringExtra("endDate") ?: ""

        setContent {
            TravelogueTheme {
                ItineraryScreen(
                    tripId = tripId,
                    tripName = tripName,
                    city = city,
                    country = country,
                    startDate = startDate,
                    endDate = endDate
                )
            }
        }
    }
}

@Composable
fun ItineraryScreen(tripId: Long,
                    tripName:String,
                    city:String,
                    country:String,
                    startDate:String,
                    endDate:String){

    val activity = LocalActivity.current

    val backgroundColor = MaterialTheme.colorScheme.background
    val titleColor = MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = TravelogueSecondaryText

    // Retrieves only the activities associated with the current trip.
    val tripActivities = TravelogueStore.activitiesForTrip(tripId)

    // Opens AddActivityActivity and receives the completed
    // activity data when the user returns to this screen.
    val addActivityLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) { result ->

        if (result.resultCode == Activity.RESULT_OK) {

            result.data?.let { data ->

                val title = data.getStringExtra("activityTitle").orEmpty()
                val date = data.getStringExtra("activityDate").orEmpty()
                val time = data.getStringExtra("activityTime").orEmpty()
                val notes = data.getStringExtra("activityNotes").orEmpty()

                // Retrieves the destination selected in Add Activity.
                val selectedCity = data.getStringExtra("activityCity").orEmpty()
                val selectedCountry = data.getStringExtra("activityCountry").orEmpty()

                // Creates a new TravelActivity and stores it
                // in the shared TravelogueStore.
                if (
                    title.isNotBlank() &&
                    selectedCity.isNotBlank() &&
                    selectedCountry.isNotBlank()
                ) {
                    TravelogueStore.addActivity(
                        TravelActivity(
                            tripName = tripName,
                            tripId = tripId,
                            title = title,
                            date = date,
                            time = time,
                            notes = notes,
                            city = selectedCity,
                            country = selectedCountry
                        )
                    )
                }
            }
        }
    }

    // Launches the Add Activity form with the trip date range.
    fun openAddActivityScreen() {

        val intent = Intent(
            activity,
            AddActivityActivity::class.java
        ).apply {

            // Identifies the trip and provides its date range.
            putExtra("tripId", tripId)
            putExtra("tripStartDate", startDate)
            putExtra("tripEndDate", endDate)
        }

        addActivityLauncher.launch(intent)
    }

    // Main scrollable layout for the Itinerary screen.
    Column(modifier = Modifier.fillMaxSize()
        .background(backgroundColor)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(start = 24.dp, top = 56.dp, end = 24.dp, bottom = 32.dp)
    ){

        // Header with back navigation.
        TravelogueHeader(
            title = "ITINERARY",
            onBackClick = {
                activity?.finish()
            }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Trip information
        Text(text = tripName.uppercase(),
            color = titleColor,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(text = "$startDate - $endDate",
            color = secondaryTextColor,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(36.dp))

        Text(text = "YOUR SCHEDULE",
            color = titleColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Shows an empty state until the first activity is added.
        if(tripActivities.isEmpty()){
            EmptyItineraryCard(
                onAddActivity = {
                    openAddActivityScreen()
                }
            )
        } else {
            // Displays every activity stored for the current trip.
            tripActivities.forEach{ travelActivity ->

                ActivityCard(
                    travelActivity = travelActivity,
                    onMarkAsVisited = {
                        // Updates the activity status and creates a visited place.
                        TravelogueStore.markActivityAsVisited(travelActivity.id)
                    }
                )


                Spacer(modifier = Modifier.height(16.dp))
            }

            // Opens the Add Activity screen.
            TravelogueButton(
                text = "+ ADD ACTIVITY",
                onClick = {
                    openAddActivityScreen()
                }
            )
        }
    }
}

// Displays the empty itinerary state and provides
// the first entry point for adding an activity.
@Composable
private fun EmptyItineraryCard(
    onAddActivity: () -> Unit
) {
    val titleColor = MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = TravelogueSecondaryText

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "📝",
                fontSize = 40.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "No activities yet",
                color = titleColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Start building your itinerary by adding activities to your trip.",
                color = secondaryTextColor,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            TravelogueButton(
                text = "+ ADD ACTIVITY",
                onClick = onAddActivity
            )
        }
    }
}

// Displays an individual itinerary activity
// and its current PLANNED or VISITED status.
@Composable
private fun ActivityCard(
    travelActivity: TravelActivity,
    onMarkAsVisited: () -> Unit
) {
    val primaryBlue = MaterialTheme.colorScheme.primary
    val visitedGreen = TravelogueVisitedGreen
    val titleColor = MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = TravelogueSecondaryText

    // Determines the visual state and whether
    // the Mark as Visited action should still be available.
    val isVisited = travelActivity.status == ActivityStatus.VISITED

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(22.dp)) {
            Text(
                text = travelActivity.date,
                color = if (isVisited) visitedGreen else primaryBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = travelActivity.time,
                color = secondaryTextColor,
                fontSize = 14.sp,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = travelActivity.title,
                color = titleColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            // Displays the destination associated with the activity.
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "📍 ${travelActivity.city}, ${travelActivity.country}",
                color = secondaryTextColor,
                fontSize = 14.sp
            )

            if (travelActivity.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = travelActivity.notes,
                    color = secondaryTextColor,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = travelActivity.status.name,
                color = if (isVisited) visitedGreen else primaryBlue,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            // Once visited, the activity keeps its history
            // but the action button is no longer displayed.
            if (!isVisited){
                Spacer(modifier = Modifier.height(16.dp))

                TravelogueButton(
                    text = "MARK AS VISITED",
                    onClick = onMarkAsVisited,
                    containerColor = TravelogueVisitedGreen
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ItineraryScreenPreview(){

    TravelogueTheme{
        ItineraryScreen(
            tripId = 1L,
            tripName = "Japan Holiday",
            city = "Tokyo",
            country = "Japan",
            startDate = "01/12/2026",
            endDate = "20/12/2026"
        )
    }
}
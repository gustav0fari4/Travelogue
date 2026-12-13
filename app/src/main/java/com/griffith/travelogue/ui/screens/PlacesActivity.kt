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
import androidx.compose.foundation.clickable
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
import com.griffith.travelogue.data.TravelPlace
import com.griffith.travelogue.data.TravelogueStore
import com.griffith.travelogue.ui.components.TravelogueButton
import com.griffith.travelogue.ui.components.TravelogueHeader
import com.griffith.travelogue.ui.theme.TravelogueSecondaryText
import com.griffith.travelogue.ui.theme.TravelogueTheme
import com.griffith.travelogue.ui.theme.TravelogueVisitedGreen

class PlacesActivity : ComponentActivity(){

    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Receives the unique ID of the current trip.
        val tripId = intent.getLongExtra("tripId", 0L)
        // Receives the current trip information from TripDashboardActivity.
        val tripName = intent.getStringExtra("tripName") ?: ""
        val city = intent.getStringExtra("city") ?: ""
        val country = intent.getStringExtra("country") ?: ""

        setContent {
            TravelogueTheme {
                PlacesScreen(
                    tripId = tripId,
                    tripName = tripName,
                    city = city,
                    country = country
                )
            }
        }
    }
}

@Composable
fun PlacesScreen(tripId: Long,
                 tripName:String,
                city: String,
                country: String) {

    val activity = LocalActivity.current

    val backgroundColor = MaterialTheme.colorScheme.background
    val titleColor = MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = TravelogueSecondaryText

    // Retrieves only the places associated with the current trip.
    val tripPlaces = TravelogueStore.placesForTrip(tripId)

    // Opens AddPlaceActivity and receives the completed
    // place information when the user returns to this screen.
    val addPlaceLauncher = rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.let {
                data ->

                val placeName = data.getStringExtra("placeName").orEmpty()
                val placeCategory = data.getStringExtra("placeCategory").orEmpty()
                val placeCity = data.getStringExtra("placeCity").orEmpty()
                val placeAddress = data.getStringExtra("placeAddress").orEmpty()
                val placeNotes = data.getStringExtra("placeNotes").orEmpty()

                // Creates a new manual Place with the initial
                // status WANT TO VISIT and stores it in TravelogueStore.
                if(placeName.isNotBlank()){
                    TravelogueStore.addPlace(
                        TravelPlace(
                            tripName = tripName,
                            tripId = tripId,
                            name = placeName,
                            category = placeCategory,
                            city = placeCity,
                            country = country,
                            address = placeAddress,
                            notes = placeNotes,
                            visited = false,

                            // Temporary coordinates for testing Tokyo Tower.
                            latitude = if (placeName.equals("Tokyo Tower", ignoreCase = true)) {
                                35.6586
                            } else {
                                null
                            },

                            longitude = if (placeName.equals("Tokyo Tower", ignoreCase = true)) {
                                139.7454
                            } else {
                                null
                            }
                        )
                    )
                }
            }
        }
    }

    // Opens the Add Place form and pre-fills the current trip city.
    fun openAddPlaceScreen() {
        val intent = Intent(activity, AddPlaceActivity::class.java)

        intent.putExtra("city", city)

        addPlaceLauncher.launch(intent)
    }

    // Main scrollable layout for the Places screen.
    Column(
        modifier = Modifier.fillMaxSize()
            .background(backgroundColor)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(start = 24.dp, top = 56.dp, end = 24.dp, bottom = 32.dp)
    ) {
        // Header with back navigation.
        TravelogueHeader(
            title = "PLACES",
            onBackClick = {
                activity?.finish()
            }
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Displays the current trip and destination information.
        Text(
            text = tripName.uppercase(),
            color = titleColor,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "$city, $country",
            color = secondaryTextColor,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = "YOUR PLACES",
            color = titleColor,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (tripPlaces.isEmpty()) {
            // Shows an empty state when the trip has no manual
            // or automatically generated places.
            EmptyPlacesCard(
                onAddPlace = {
                    openAddPlaceScreen()
                }
            )
        } else {
            // Displays every Place associated with the current trip.
            tripPlaces.forEach {
                travelPlace -> PlaceCard(
                travelPlace = travelPlace,
                onOpenPlace = {

                // Passes the selected Place information
                        // to the Place Details screen.
                        val intent = Intent(activity, PlaceDetailsActivity::class.java).apply{
                            putExtra("placeName", travelPlace.name)
                            putExtra("placeCategory", travelPlace.category)
                            putExtra("placeCity", travelPlace.city)
                            putExtra("country", travelPlace.country)
                            putExtra("placeAddress", travelPlace.address)
                            putExtra("placeNotes", travelPlace.notes)
                            putExtra("placeVisited", travelPlace.visited)

                            // Sends geographic coordinates when available.
                            travelPlace.latitude?.let { latitude ->
                                putExtra("latitude", latitude)
                            }

                            travelPlace.longitude?.let { longitude ->
                                putExtra("longitude", longitude)
                            }
                        }
                        activity?.startActivity(intent)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
            // Opens the Add Place screen.
            TravelogueButton(
                text = "+ ADD PLACE",
                onClick = {
                    openAddPlaceScreen()
                }
            )
        }
    }
}

// Displays the initial Places state and allows
// the user to add the first Place manually
@Composable
private fun EmptyPlacesCard(
    onAddPlace: () -> Unit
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
                text = "No places yet",
                color = titleColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Add a place manually or mark an itinerary activity as visited.",
                color = secondaryTextColor,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            TravelogueButton(
                text = "ADD PLACE",
                onClick = onAddPlace
            )
        }
    }
}

// Displays an individual Place and opens its
// details when the card is selected.
@Composable
private fun PlaceCard(
    travelPlace: TravelPlace,
    onOpenPlace: () -> Unit
) {
    val primaryBlue = MaterialTheme.colorScheme.primary
    val visitedGreen = TravelogueVisitedGreen
    val titleColor = MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = TravelogueSecondaryText
    // Makes the entire card selectable instead of requiring
    // a separate Open Details button.
    Card(modifier = Modifier.fillMaxWidth().clickable { onOpenPlace() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ){
        Column(modifier = Modifier.fillMaxWidth().padding(22.dp)) {
            Text(text = travelPlace.category.uppercase(),
                color = if (travelPlace.visited){
                    visitedGreen
                } else {
                    primaryBlue
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = travelPlace.name,
                color = titleColor,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = travelPlace.city,
                color = secondaryTextColor,
                fontSize = 14.sp
            )

            // Optional address and notes are displayed only when available.
            if(travelPlace.address.isNotBlank()){
                Spacer(modifier = Modifier.height(6.dp))

                Text(text = travelPlace.address,
                    color = secondaryTextColor,
                    fontSize = 14.sp
                )
            }

            if(travelPlace.notes.isNotBlank()){
                Spacer(modifier = Modifier.height(12.dp))

                Text(text = travelPlace.notes,
                    color = secondaryTextColor,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Uses green for visited places and blue for places
            // that are still marked as WANT TO VISIT.
            Text(
                text = if(travelPlace.visited){
                    "VISITED"
                } else {
                    "WANT TO VISIT"
                },
                color = if(travelPlace.visited){
                    visitedGreen
                } else {
                    primaryBlue
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

        }
    }
}

@Preview(showBackground = true)
@Composable
fun PlacesScreenPreview(){

    TravelogueTheme{
        PlacesScreen(
            tripId = 1L,
            tripName = "Japan Dream",
            city = "Tokyo",
            country = "Japan"
        )
    }
}
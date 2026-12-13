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
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import com.griffith.travelogue.data.TravelogueStore
import com.griffith.travelogue.ui.components.TravelogueHeader
import com.griffith.travelogue.ui.theme.TravelogueTheme

class TripMapActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val tripId = intent.getLongExtra("tripId", 0L)
        val tripName = intent.getStringExtra("tripName") ?: ""

        setContent {
            TravelogueTheme {
                TripMapScreen(
                    tripId = tripId,
                    tripName = tripName
                )
            }
        }
    }
}

@Composable
fun TripMapScreen(
    tripId: Long,
    tripName: String
) {
    val activity = LocalActivity.current

    // Retrieves places belonging to the selected trip.
    val tripPlaces = TravelogueStore.placesForTrip(tripId)

    // Keeps only places with valid geographic coordinates.
    val mappedPlaces = tripPlaces.filter { place ->
        val latitude = place.latitude
        val longitude = place.longitude

        latitude != null &&
                longitude != null &&
                latitude in -90.0..90.0 &&
                longitude in -180.0..180.0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                start = 24.dp,
                top = 56.dp,
                end = 24.dp,
                bottom = 32.dp
            )
    ) {

        TravelogueHeader(
            title = "TRIP MAP",
            onBackClick = {
                activity?.finish()
            }
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = tripName.uppercase(),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 24.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (mappedPlaces.isNotEmpty()) {

            // Uses the first mapped place as the initial camera position.
            val firstPlace = mappedPlaces.first()

            val initialLocation = LatLng(
                firstPlace.latitude!!,
                firstPlace.longitude!!
            )

            // Tracks whether Google Maps has finished loading.
            var isMapLoaded by remember {
                mutableStateOf(false)
            }

            val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(
                    initialLocation,
                    10f
                )
            }

            // Automatically adjusts the camera to include all mapped places.
            LaunchedEffect(mappedPlaces, isMapLoaded) {

                if (!isMapLoaded) return@LaunchedEffect

                if (mappedPlaces.size > 1) {

                    val boundsBuilder = LatLngBounds.Builder()

                    mappedPlaces.forEach { place ->
                        boundsBuilder.include(
                            LatLng(
                                place.latitude!!,
                                place.longitude!!
                            )
                        )
                    }

                    val bounds = boundsBuilder.build()

                    cameraPositionState.animate(
                        update = CameraUpdateFactory.newLatLngBounds(
                            bounds,
                            120
                        ),
                        durationMs = 1000
                    )
                }
            }

            GoogleMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(450.dp),
                cameraPositionState = cameraPositionState,
                onMapLoaded = {
                    isMapLoaded = true
                }
            ) {

                // Displays a marker for each place with valid coordinates.
                mappedPlaces.forEach { place ->

                    val markerState = rememberUpdatedMarkerState(
                        position = LatLng(
                            place.latitude!!,
                            place.longitude!!
                        )
                    )

                    Marker(
                        state = markerState,
                        title = place.name,
                        snippet = "${place.city}, ${place.country}",

                        // Opens Place Details when the marker is selected.
                        onClick = {

                            val intent = Intent(
                                activity,
                                PlaceDetailsActivity::class.java
                            ).apply {
                                putExtra("placeName", place.name)
                                putExtra("placeCategory", place.category)
                                putExtra("placeCity", place.city)
                                putExtra("country", place.country)
                                putExtra("placeAddress", place.address)
                                putExtra("placeNotes", place.notes)
                                putExtra("placeVisited", place.visited)

                                place.latitude?.let {
                                    putExtra("latitude", it)
                                }

                                place.longitude?.let {
                                    putExtra("longitude", it)
                                }
                            }

                            activity?.startActivity(intent)

                            true
                        }
                    )
                }
            }

        } else {

            Text(
                text = "No mapped places available for this trip.",
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp
            )
        }
    }
}
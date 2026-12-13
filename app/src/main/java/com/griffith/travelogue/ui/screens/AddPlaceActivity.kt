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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.griffith.travelogue.ui.components.TravelogueButton
import com.griffith.travelogue.ui.components.TravelogueHeader
import com.griffith.travelogue.ui.components.TravelogueTextField
import com.griffith.travelogue.ui.theme.TravelogueSecondaryText
import com.griffith.travelogue.ui.theme.TravelogueTheme

class AddPlaceActivity : ComponentActivity(){

    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        // Receives the trip city so the form can be pre-filled for the user.
        val defaultCity = intent.getStringExtra("city") ?: ""

        setContent {
            TravelogueTheme {
                AddPlaceScreen(defaultCity = defaultCity)
            }
        }
    }
}

@Composable
fun AddPlaceScreen(defaultCity: String){

    val activity = LocalActivity.current

    // App colours used to keep the form consistent with the other screens.
    val backgroundColor = MaterialTheme.colorScheme.background
    val secondaryTextColor = TravelogueSecondaryText

    // Stores the values entered by the user in the Add Place form.
    var placeName by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var city by remember { mutableStateOf(defaultCity) }
    var country by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Main scrollable layout for the Add Place screen.
    Column(modifier = Modifier.fillMaxSize()
        .background(backgroundColor)
        .verticalScroll(rememberScrollState())
        .navigationBarsPadding()
        .padding(start = 24.dp, top = 56.dp, end = 24.dp, bottom = 32.dp)
    ){
        // Header with back navigation.
        TravelogueHeader(
            title = "ADD PLACE",
            onBackClick = {
                activity?.finish()
            }
        )

        Text(text = "Save somewhere you want to visit.",
            color = secondaryTextColor,
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        TravelogueTextField(
            value = placeName,
            onValueChange = { placeName = it },
            label = "Place Name",
            placeholder = "e.g. Tokyo Tower"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TravelogueTextField(
            value = category,
            onValueChange = { category = it },
            label = "Category",
            placeholder = "e.g. Attraction"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // The city is pre-filled from the current trip but can still be edited.
        TravelogueTextField(
            value = city,
            onValueChange = { city = it },
            label = "City",
            placeholder = "e.g. Tokyo"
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
            value = address,
            onValueChange = { address = it },
            label = "Address (optional)",
            placeholder = "e.g. 4 Chome-2-4 Shibakoen"
        )

        Spacer(modifier = Modifier.height(16.dp))

        TravelogueTextField(
            value = notes,
            onValueChange = { notes = it },
            label = "Notes (optional)",
            placeholder = "e.g. Visit before sunset",
            singleLine = false,
            minLines = 3,
            maxLines = 5,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Packages the new place data and returns it to PlacesActivity.
        TravelogueButton(
            text = "ADD TO PLACES",
            onClick = {
                if (
                    placeName.isNotBlank() &&
                    category.isNotBlank() &&
                    city.isNotBlank() &&
                    country.isNotBlank()
                ) {
                    val resultIntent = Intent().apply {
                        putExtra("placeName", placeName)
                        putExtra("placeCategory", category)
                        putExtra("placeCity", city)
                        putExtra("placeCountry", country)
                        putExtra("placeAddress", address)
                        putExtra("placeNotes", notes)
                    }

                    // Sends the place back to the previous screen.
                    activity?.setResult(
                        Activity.RESULT_OK,
                        resultIntent
                    )

                    activity?.finish()
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Place details can be edited later.",
            color = secondaryTextColor,
            fontSize = 13.sp
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AddPlaceScreenPreview(){
    TravelogueTheme{
        AddPlaceScreen(defaultCity = "Tokyo")
    }
}
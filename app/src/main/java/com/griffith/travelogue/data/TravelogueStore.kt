package com.griffith.travelogue.data

import androidx.compose.runtime.mutableStateListOf

// Represents a trip created by the user.
// Each trip has its own identity and travel information.
data class TravelTrip(
    val id: Long = TravelogueStore.generateId(),
    val name: String,
    val country: String,
    val city: String,
    val startDate: String,
    val endDate: String,
    val notes: String
)

// Represents a city included in a trip.
// Each city belongs to a specific trip.
data class TravelCity(
    val id: Long = TravelogueStore.generateId(),
    val tripId: Long,
    val name: String,
    val country: String,
    val startDate: String = "",
    val endDate: String = ""
)

// Represents the current state of an itinerary activity.
enum class ActivityStatus {
    PLANNED,
    VISITED
}

// Stores the information required for an itinerary activity.
// New activities are PLANNED by default.
data class TravelActivity(val id: Long = TravelogueStore.generateId(),
                          val tripName: String,
                          val tripId: Long = 0L,
                          val title: String,
                          val date: String,
                          val time: String,
                          val notes: String,
                          val city: String,
                          val country: String,
                          val status: ActivityStatus = ActivityStatus.PLANNED
)

// Stores information about a place associated with a trip.
// sourceActivityId links a Place to an itinerary activity when
// the Place was created automatically after an activity was visited.
data class TravelPlace(val id: Long = TravelogueStore.generateId(),
                       val tripName: String,
                       val tripId: Long = 0L,
                       val name: String,
                       val category: String,
                       val city: String,
                       val country: String,
                       val address: String,
                       val notes: String,
                       val visited: Boolean = false,
                       val sourceActivityId: Long? = null
)

// Provides a shared in-memory data store for activities and places.
// mutableStateListOf allows Jetpack Compose screens to react to changes.
object TravelogueStore {

    // Generates unique IDs for trips, activities and places.
    private var nextId = System.currentTimeMillis()

    @Synchronized
    fun generateId(): Long {
        return nextId++
    }

    // Stores trips created by the user.
    val trips = mutableStateListOf<TravelTrip>()

    // Stores itinerary activities.
    val activities = mutableStateListOf<TravelActivity>()

    // Stores places associated with trips.
    val places = mutableStateListOf<TravelPlace>()

    // Stores cities associated with trips.
    val cities = mutableStateListOf<TravelCity>()

    // Adds a new trip to the shared collection.
    fun addTrip(travelTrip: TravelTrip) {
        trips.add(travelTrip)
    }

    // Adds a city only if it does not already exist in the same trip.
    fun addCity(travelCity: TravelCity): Boolean {

        val cityAlreadyExists = cities.any {
            it.tripId == travelCity.tripId &&
                    it.name.trim().equals(
                        travelCity.name.trim(),
                        ignoreCase = true
                    )
        }

        if (cityAlreadyExists) {
            return false
        }

        cities.add(travelCity)
        return true
    }

    // Updates an existing city while preserving its unique ID.
    // Prevents duplicate city names within the same trip.
    fun updateCity(updatedCity: TravelCity): Boolean {

        // Finds the city using its unique ID.
        val cityIndex = cities.indexOfFirst {
            it.id == updatedCity.id
        }

        // Stops if the city does not exist.
        if (cityIndex == -1) {
            return false
        }

        // Checks whether another city already uses the same name.
        val cityAlreadyExists = cities.any {
            it.tripId == updatedCity.tripId &&
                    it.id != updatedCity.id &&
                    it.name.trim().equals(
                        updatedCity.name.trim(),
                        ignoreCase = true
                    )
        }

        if (cityAlreadyExists) {
            return false
        }

        // Updates the city without creating a new entry.
        cities[cityIndex] = updatedCity

        return true
    }

    // Removes a city using its unique ID.
    fun deleteCity(cityId: Long): Boolean {

        val cityIndex = cities.indexOfFirst {
            it.id == cityId
        }

        if (cityIndex == -1) {
            return false
        }

        cities.removeAt(cityIndex)
        return true
    }

    // Returns only cities belonging to the selected trip.
    fun citiesForTrip(tripId: Long): List<TravelCity> {
        return cities.filter {
            it.tripId == tripId
        }
    }

    // Returns only activities associated with the selected trip ID.
    fun activitiesForTrip(tripId: Long): List<TravelActivity> {
        return activities.filter {
            it.tripId == tripId
        }
    }

    // Returns only places associated with the selected trip ID.
    fun placesForTrip(tripId: Long): List<TravelPlace> {
        return places.filter {
            it.tripId == tripId
        }
    }

    // Adds a new activity to the shared itinerary collection.
    fun addActivity(travelActivity: TravelActivity){
        activities.add(travelActivity)
    }

    // Adds a new place to the shared places collection.
    fun addPlace(travelPlace: TravelPlace){
        places.add(travelPlace)
    }

    // Changes an itinerary activity from PLANNED to VISITED
    // and automatically creates a corresponding visited Place.
    fun markActivityAsVisited(activityId: Long) {

        // Finds the activity using its unique ID.
        val activityIndex = activities.indexOfFirst {
            it.id == activityId
        }

        // Stops the operation if the activity cannot be found.
        if (activityIndex == -1) {
            return
        }

        val currentActivity = activities[activityIndex]

        // Updates the existing activity while preserving its other data.
        activities[activityIndex] = currentActivity.copy(status = ActivityStatus.VISITED)

        // Prevents the same activity from creating duplicate Places.
        val alreadyAddedToPlaces = places.any { it.sourceActivityId == currentActivity.id }

        if (!alreadyAddedToPlaces) {
            // Creates a visited Place using information
            // from the completed itinerary activity.
            places.add(
                TravelPlace(
                    tripName = currentActivity.tripName,
                    tripId = currentActivity.tripId,
                    name = currentActivity.title,
                    category = "Itinerary activity",
                    city = currentActivity.city,
                    country = currentActivity.country,
                    address = "",
                    notes = currentActivity.notes,
                    visited = true,
                    sourceActivityId = currentActivity.id
                )
            )
        }
    }
}
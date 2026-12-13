package com.griffith.travelogue.data

import androidx.compose.runtime.mutableStateListOf
import com.griffith.travelogue.utils.parseDate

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
                       val sourceActivityId: Long? = null,

                        // Geographic coordinates used to display the place on a map.
                       val latitude: Double? = null,
                       val longitude: Double? = null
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

    // Updates an existing trip while preserving its unique ID.
    fun updateTrip(updatedTrip: TravelTrip): Boolean {

        // Finds the trip using its unique ID.
        val tripIndex = trips.indexOfFirst {
            it.id == updatedTrip.id
        }

        // Stops if the trip does not exist.
        if (tripIndex == -1) {
            return false
        }

        // Retrieves the original trip before updating it.
        val originalTrip = trips[tripIndex]

        // Validates the updated trip dates.
        val newStartDate = parseDate(updatedTrip.startDate)
        val newEndDate = parseDate(updatedTrip.endDate)

        if (newStartDate == null || newEndDate == null ||
            newEndDate.before(newStartDate)
        ) {
            return false
        }

        // Checks whether existing city dates fit within the new trip period.
        val citiesHaveInvalidDates = cities.any { city ->

            if (city.tripId != updatedTrip.id ||
                (city.startDate.isBlank() && city.endDate.isBlank())
            ) {
                false
            } else {
                val cityStart = parseDate(city.startDate)
                val cityEnd = parseDate(city.endDate)

                cityStart == null ||
                        cityEnd == null ||
                        cityEnd.before(cityStart) ||
                        cityStart.before(newStartDate) ||
                        cityEnd.after(newEndDate)
            }
        }

        // Prevents updating the trip if any city falls outside its dates.
        if (citiesHaveInvalidDates) {
            return false
        }

        // Finds the original primary city.
        val primaryCityIndex = cities.indexOfFirst {
            it.tripId == updatedTrip.id &&
                    it.name.equals(originalTrip.city, ignoreCase = true)
        }

        // Prevents renaming the primary city to an existing destination.
        val duplicatePrimaryCity = cities.any {
            it.tripId == updatedTrip.id &&
                    it.name.trim().equals(
                        updatedTrip.city.trim(),
                        ignoreCase = true
                    ) &&
                    cities.indexOf(it) != primaryCityIndex
        }

        // Checks whether existing activities remain within
        // the updated trip date range.
        val activitiesHaveInvalidDates = activities.any { travelActivity ->

            if (travelActivity.tripId != updatedTrip.id) {
                false
            } else {

                val activityDate = parseDate(travelActivity.date)

                activityDate == null ||
                        activityDate.before(newStartDate) ||
                        activityDate.after(newEndDate)
            }
        }

        // Prevents updating the trip if existing activities
        // would fall outside the new travel period.
        if (activitiesHaveInvalidDates) {
            return false
        }

        if (duplicatePrimaryCity) {
            return false
        }

        // Updates the primary city while preserving its ID.
        if (primaryCityIndex != -1) {

            val primaryCity = cities[primaryCityIndex]

            cities[primaryCityIndex] = primaryCity.copy(
                name = updatedTrip.city.trim(),
                country = updatedTrip.country.trim()
            )
        }

        // Updates the country for all destinations.
        cities.indices.forEach { index ->

            val currentCity = cities[index]

            if (currentCity.tripId == updatedTrip.id) {
                cities[index] = currentCity.copy(
                    country = updatedTrip.country.trim()
                )
            }
        }

        // Updates the existing trip without creating a duplicate.
        trips[tripIndex] = updatedTrip

        // Updates the trip name in associated itinerary activities.
        activities.indices.forEach { index ->

            val currentActivity = activities[index]

            if (currentActivity.tripId == updatedTrip.id) {
                activities[index] = currentActivity.copy(
                    tripName = updatedTrip.name,
                    country = updatedTrip.country
                )
            }
        }

        // Updates the trip name in associated places.
        places.indices.forEach { index ->

            val currentPlace = places[index]

            if (currentPlace.tripId == updatedTrip.id) {
                places[index] = currentPlace.copy(
                    tripName = updatedTrip.name,
                    country = updatedTrip.country
                )
            }
        }

        return true
    }

    // Deletes a trip and all its associated data.
    fun deleteTrip(tripId: Long): Boolean {

        // Finds the trip using its unique ID.
        val tripIndex = trips.indexOfFirst {
            it.id == tripId
        }

        // Stops if the trip does not exist.
        if (tripIndex == -1) {
            return false
        }

        // Removes all cities associated with the trip.
        cities.removeAll {
            it.tripId == tripId
        }

        // Removes all itinerary activities associated with the trip.
        activities.removeAll {
            it.tripId == tripId
        }

        // Removes all places associated with the trip.
        places.removeAll {
            it.tripId == tripId
        }

        // Finally, removes the trip itself.
        trips.removeAt(tripIndex)

        return true
    }

    // Adds a city only if it does not already exist in the same trip.
    fun addCity(travelCity: TravelCity): Boolean {

        // Checks whether the city already exists in this trip.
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

        // Adds the new city.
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

        // Retrieves the original city before updating it.
        val originalCity = cities[cityIndex]

        // Parses the updated city dates.
        val cityStartDate = parseDate(updatedCity.startDate)
        val cityEndDate = parseDate(updatedCity.endDate)

        // Both dates must be empty or form a valid range.
        val cityDatesAreEmpty =
            updatedCity.startDate.isBlank() &&
                    updatedCity.endDate.isBlank()

        val cityDatesAreValid =
            cityStartDate != null &&
                    cityEndDate != null &&
                    !cityEndDate.before(cityStartDate)

        if (!cityDatesAreEmpty && !cityDatesAreValid) {
            return false
        }

        // Checks whether existing activities remain within the city's dates.
        if (!cityDatesAreEmpty) {

            val activitiesOutsideCityDates = activities.any { travelActivity ->

                if (
                    travelActivity.tripId != updatedCity.tripId ||
                    !travelActivity.city.equals(
                        originalCity.name,
                        ignoreCase = true
                    )
                ) {
                    false
                } else {

                    val activityDate = parseDate(travelActivity.date)

                    activityDate == null ||
                            activityDate.before(cityStartDate) ||
                            activityDate.after(cityEndDate)
                }
            }

            if (activitiesOutsideCityDates) {
                return false
            }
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

        // Updates the city while preserving its unique ID.
        cities[cityIndex] = updatedCity

        // Updates activities associated with the original city.
        activities.indices.forEach { index ->

            val currentActivity = activities[index]

            if (
                currentActivity.tripId == updatedCity.tripId &&
                currentActivity.city.equals(
                    originalCity.name,
                    ignoreCase = true
                )
            ) {
                activities[index] = currentActivity.copy(
                    city = updatedCity.name,
                    country = updatedCity.country
                )
            }
        }

        // Updates places associated with the original city.
        places.indices.forEach { index ->

            val currentPlace = places[index]

            if (
                currentPlace.tripId == updatedCity.tripId &&
                currentPlace.city.equals(
                    originalCity.name,
                    ignoreCase = true
                )
            ) {
                places[index] = currentPlace.copy(
                    city = updatedCity.name,
                    country = updatedCity.country
                )
            }
        }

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

        // Retrieves the city selected for deletion.
        val cityToDelete = cities[cityIndex]

        // Checks whether the city has associated activities.
        val hasActivities = activities.any {
            it.tripId == cityToDelete.tripId &&
                    it.city.equals(cityToDelete.name, ignoreCase = true)
        }

        // Checks whether the city has associated places.
        val hasPlaces = places.any {
            it.tripId == cityToDelete.tripId &&
                    it.city.equals(cityToDelete.name, ignoreCase = true)
        }

        // Prevents deleting a city that contains activities or places.
        if (hasActivities || hasPlaces) {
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
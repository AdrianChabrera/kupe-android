package app.kupe.data.repository

import app.kupe.core.network.safeCall
import app.kupe.data.remote.AddDestinationRequest
import app.kupe.data.remote.OccupiedDatesResponse
import app.kupe.data.remote.TripDetailResponse
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.data.remote.TripRequest
import app.kupe.data.remote.TripResponse
import app.kupe.data.remote.TripSummaryResponse
import app.kupe.data.remote.TripVisibility
import app.kupe.data.remote.TripsApi

class TripsRepository(private val api: TripsApi) {

    suspend fun listTrips(): Result<List<TripSummaryResponse>> = safeCall { api.listTrips() }

    suspend fun trip(tripId: String, language: String?): Result<TripDetailResponse> =
        safeCall { api.trip(tripId, language) }

    suspend fun createTrip(
        name: String,
        description: String,
        visibility: TripVisibility,
    ): Result<TripResponse> = safeCall {
        api.createTrip(
            TripRequest(
                name = name.trim(),
                description = description.trim().ifEmpty { null },
                visibility = visibility,
            ),
        )
    }

    suspend fun tripDestinations(tripId: String, language: String?): Result<List<TripDestinationResponse>> =
        safeCall { api.tripDestinations(tripId, language) }

    suspend fun addDestination(
        tripId: String, placeId: String, startIso: String, endIso: String,
    ): Result<TripDestinationResponse> = safeCall {
        api.addDestination(AddDestinationRequest(tripId, placeId, startIso, endIso))
    }

    suspend fun destinations(language: String?): Result<List<TripDestinationResponse>> =
        safeCall { api.destinations(language) }

    suspend fun occupiedDates(): Result<List<OccupiedDatesResponse>> = safeCall { api.occupiedDates() }
}
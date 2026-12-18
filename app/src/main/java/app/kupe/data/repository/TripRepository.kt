package app.kupe.data.repository

import app.kupe.core.network.ApiException
import app.kupe.core.network.safeCall
import app.kupe.data.remote.AddDestinationRequest
import app.kupe.data.remote.DestinationVisitResponse
import app.kupe.data.remote.OccupiedDatesResponse
import app.kupe.data.remote.TripDetailResponse
import app.kupe.data.remote.TripDestinationRequest
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.data.remote.TripRequest
import app.kupe.data.remote.TripResponse
import app.kupe.data.remote.TripSummaryResponse
import app.kupe.data.remote.TripVisibility
import app.kupe.data.remote.TripsApi
import app.kupe.data.remote.VisitedDestinationResponse
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class TripsRepository(private val api: TripsApi) {

    private val _tripDeleted = MutableSharedFlow<String>(extraBufferCapacity = 8)

    val tripDeleted: SharedFlow<String> = _tripDeleted.asSharedFlow()

    suspend fun listTrips(): Result<List<TripSummaryResponse>> = safeCall { api.listTrips() }

    suspend fun trip(tripId: String, language: String?): Result<TripDetailResponse> =
        safeCall { api.trip(tripId, language) }

    suspend fun createTrip(
        name: String,
        description: String,
        visibility: TripVisibility,
        destinations: List<TripDestinationRequest>?,
    ): Result<TripDetailResponse> = safeCall {
        api.createTrip(
            TripRequest(
                name = name.trim(),
                description = description.trim().ifEmpty { null },
                visibility = visibility,
                destinations = destinations,
            ),
        )
    }

    suspend fun editTrip(
        tripId: String,
        name: String,
        description: String,
        visibility: TripVisibility,
        destinations: List<TripDestinationRequest>?,
        language: String?,
    ): Result<TripDetailResponse> = safeCall {
        api.editTrip(
            tripId,
            TripRequest(
                name = name.trim(),
                description = description.trim().ifEmpty { null },
                visibility = visibility,
                destinations = destinations,
            ),
            language,
        )
    }

    suspend fun deleteTrip(tripId: String): Result<Unit> {
        val result = safeCall { api.deleteTrip(tripId) }
        val gone = result.isSuccess ||
            (result.exceptionOrNull() as? ApiException)?.kind == ApiException.Kind.NOT_FOUND
        if (!gone) return result
        _tripDeleted.emit(tripId)
        return Result.success(Unit)
    }

    suspend fun tripDestinations(tripId: String, language: String?): Result<List<TripDestinationResponse>> =
        safeCall { api.tripDestinations(tripId, language) }

    suspend fun addDestination(
        tripId: String, placeId: String, startIso: String, endIso: String,
    ): Result<TripDestinationResponse> = safeCall {
        api.addDestination(tripId, AddDestinationRequest(placeId, startIso, endIso))
    }

    suspend fun visitedDestinations(language: String?): Result<List<VisitedDestinationResponse>> =
        safeCall { api.visitedDestinations(language) }

    suspend fun destinationVisits(placeId: String): Result<List<DestinationVisitResponse>> =
        safeCall { api.destinationVisits(placeId) }

    suspend fun occupiedDates(): Result<List<OccupiedDatesResponse>> = safeCall { api.occupiedDates() }
}